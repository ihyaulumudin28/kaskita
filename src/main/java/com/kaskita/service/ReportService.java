package com.kaskita.service;

import com.kaskita.dto.DashboardResponse;
import com.kaskita.dto.DashboardResponse.ArusKas;
import com.kaskita.dto.DashboardResponse.Ringkasan;
import com.kaskita.dto.DashboardResponse.StatusIuran;
import com.kaskita.dto.LaporanBulanan;
import com.kaskita.dto.PenunggakResponse;
import com.kaskita.dto.TransactionResponse;
import com.kaskita.model.CashTransaction;
import com.kaskita.model.Due;
import com.kaskita.model.JenisTransaksi;
import com.kaskita.model.Member;
import com.kaskita.repository.CashTransactionRepository;
import com.kaskita.repository.DueRepository;
import com.kaskita.util.Indo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Ringkasan dashboard, laporan bulanan, dan daftar penunggak. */
@Service
public class ReportService {

    private final CashTransactionRepository transactionRepository;
    private final DueRepository dueRepository;
    private final TransactionService transactionService;
    private final IuranRules rules;
    private final Clock clock;

    public ReportService(CashTransactionRepository transactionRepository, DueRepository dueRepository,
                         TransactionService transactionService, IuranRules rules, Clock clock) {
        this.transactionRepository = transactionRepository;
        this.dueRepository = dueRepository;
        this.transactionService = transactionService;
        this.rules = rules;
        this.clock = clock;
    }

    private static long nz(Long nilai) {
        return nilai == null ? 0L : nilai;
    }

    private long total(JenisTransaksi jenis, YearMonth ym) {
        return nz(transactionRepository.totalByJenisAntara(jenis, ym.atDay(1), ym.atEndOfMonth()));
    }

    private Long persen(long sekarang, long lalu) {
        if (lalu <= 0) {
            return null;
        }
        return Math.round((sekarang - lalu) * 100.0 / lalu);
    }

    @Transactional(readOnly = true)
    public DashboardResponse dashboard() {
        YearMonth sekarang = YearMonth.now(clock);
        YearMonth lalu = sekarang.minusMonths(1);

        long masukIni = total(JenisTransaksi.MASUK, sekarang);
        long keluarIni = total(JenisTransaksi.KELUAR, sekarang);
        long masukLalu = total(JenisTransaksi.MASUK, lalu);
        long keluarLalu = total(JenisTransaksi.KELUAR, lalu);
        String namaBulanLalu = Indo.bulan(lalu.getMonthValue());

        List<ArusKas> arus = new ArrayList<>();
        for (int i = 3; i >= 0; i--) {
            YearMonth ym = sekarang.minusMonths(i);
            arus.add(new ArusKas(ym.toString(), Indo.bulanPendek(ym.getMonthValue()),
                    total(JenisTransaksi.MASUK, ym), total(JenisTransaksi.KELUAR, ym)));
        }

        List<Due> tagihanIni = dueRepository.findByPeriode(sekarang.toString());
        int lunas = 0;
        int belum = 0;
        int terlambat = 0;
        for (Due d : tagihanIni) {
            switch (rules.status(d)) {
                case LUNAS -> lunas++;
                case BELUM_BAYAR -> belum++;
                case TERLAMBAT -> terlambat++;
            }
        }
        int tunggakanLalu = 0;
        for (Due d : dueRepository.findBelumLunas()) {
            if (!d.getPeriode().equals(sekarang.toString())
                    && rules.status(d) == com.kaskita.model.StatusIuran.TERLAMBAT) {
                tunggakanLalu++;
            }
        }
        StatusIuran statusIuran = new StatusIuran(!tagihanIni.isEmpty(), tagihanIni.size(), lunas, belum,
                terlambat, tunggakanLalu, rules.jatuhTempo(sekarang.toString()));

        List<TransactionResponse> terbaru = transactionRepository.findTop5ByOrderByTanggalDescIdDesc()
                .stream().map(TransactionResponse::dari).toList();

        return new DashboardResponse(sekarang.toString(), Indo.bulanTahun(sekarang),
                Indo.bulan(sekarang.getMonthValue()), transactionService.saldo(),
                new Ringkasan(masukIni, persen(masukIni, masukLalu), namaBulanLalu),
                new Ringkasan(keluarIni, persen(keluarIni, keluarLalu), namaBulanLalu),
                statusIuran, arus, terbaru);
    }

    /** Satu baris per bulan, dari bulan berjalan mundur sampai bulan transaksi pertama. */
    @Transactional(readOnly = true)
    public List<LaporanBulanan> laporanBulanan() {
        YearMonth sekarang = YearMonth.now(clock);
        LocalDate tertua = transactionRepository.tanggalTertua();
        YearMonth mulai = tertua == null ? sekarang : YearMonth.from(tertua);
        if (mulai.isAfter(sekarang)) {
            mulai = sekarang;
        }
        List<LaporanBulanan> hasil = new ArrayList<>();
        for (YearMonth ym = sekarang; !ym.isBefore(mulai); ym = ym.minusMonths(1)) {
            long masuk = total(JenisTransaksi.MASUK, ym);
            long keluar = total(JenisTransaksi.KELUAR, ym);
            long saldoAkhir = nz(transactionRepository.totalByJenisSampai(JenisTransaksi.MASUK, ym.atEndOfMonth()))
                    - nz(transactionRepository.totalByJenisSampai(JenisTransaksi.KELUAR, ym.atEndOfMonth()));
            hasil.add(new LaporanBulanan(ym.toString(), Indo.bulanTahun(ym), masuk, keluar, saldoAkhir,
                    ym.equals(sekarang) ? "Berjalan" : "Selesai"));
        }
        return hasil;
    }

    /** Anggota yang masih punya tagihan melewati jatuh tempo, dikelompokkan per anggota. */
    @Transactional(readOnly = true)
    public List<PenunggakResponse> penunggak() {
        LocalDate hariIni = LocalDate.now(clock);
        Map<Long, List<Due>> perAnggota = new LinkedHashMap<>();
        for (Due d : dueRepository.findBelumLunas()) {
            if (rules.status(d) == com.kaskita.model.StatusIuran.TERLAMBAT) {
                perAnggota.computeIfAbsent(d.getMember().getId(), k -> new ArrayList<>()).add(d);
            }
        }
        List<PenunggakResponse> hasil = new ArrayList<>();
        for (List<Due> daftar : perAnggota.values()) {
            Member m = daftar.get(0).getMember();
            long total = daftar.stream().mapToLong(Due::getNominal).sum();
            List<String> periode = daftar.stream()
                    .map(d -> Indo.bulanTahun(YearMonth.parse(d.getPeriode())))
                    .toList();
            long hariMaks = daftar.stream()
                    .mapToLong(d -> ChronoUnit.DAYS.between(rules.jatuhTempo(d.getPeriode()), hariIni))
                    .max().orElse(0L);
            hasil.add(new PenunggakResponse(m.getId(), m.getNama(), m.getNim(), Indo.inisial(m.getNama()),
                    daftar.size(), total, periode, hariMaks));
        }
        hasil.sort(Comparator.comparingLong(PenunggakResponse::total).reversed()
                .thenComparing(PenunggakResponse::nama));
        return hasil;
    }
}
