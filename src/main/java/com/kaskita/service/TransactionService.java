package com.kaskita.service;

import com.kaskita.config.KasKitaProperties;
import com.kaskita.dto.TransactionRequest;
import com.kaskita.dto.TransactionResponse;
import com.kaskita.exception.BusinessException;
import com.kaskita.model.CashTransaction;
import com.kaskita.model.JenisTransaksi;
import com.kaskita.repository.CashTransactionRepository;
import com.kaskita.util.Indo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;

/** Pencatatan donasi dan pengeluaran, serta perhitungan saldo kas. */
@Service
public class TransactionService {

    private final CashTransactionRepository repository;
    private final KasKitaProperties props;
    private final InputValidator validator;
    private final ActivityLogService activityLog;
    private final Clock clock;

    public TransactionService(CashTransactionRepository repository, KasKitaProperties props,
                              InputValidator validator, ActivityLogService activityLog, Clock clock) {
        this.repository = repository;
        this.props = props;
        this.validator = validator;
        this.activityLog = activityLog;
        this.clock = clock;
    }

    private static long nz(Long nilai) {
        return nilai == null ? 0L : nilai;
    }

    /** Saldo = total uang masuk dikurangi total uang keluar dari seluruh riwayat. */
    @Transactional(readOnly = true)
    public long saldo() {
        return nz(repository.totalByJenis(JenisTransaksi.MASUK)) - nz(repository.totalByJenis(JenisTransaksi.KELUAR));
    }

    /** Filter jenis dan kategori boleh kosong; periode berformat yyyy-MM, kosong atau "semua" berarti semua. */
    @Transactional(readOnly = true)
    public List<TransactionResponse> cari(String jenis, String kategori, String periode) {
        JenisTransaksi jenisFilter = null;
        if (jenis != null && !jenis.isBlank()) {
            try {
                jenisFilter = JenisTransaksi.valueOf(jenis.trim().toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new BusinessException("Jenis transaksi tidak dikenal.");
            }
        }
        LocalDate dari = null;
        LocalDate sampai = null;
        if (periode != null && !periode.isBlank() && !periode.equalsIgnoreCase("semua")) {
            try {
                YearMonth ym = YearMonth.parse(periode.trim());
                dari = ym.atDay(1);
                sampai = ym.atEndOfMonth();
            } catch (DateTimeException e) {
                throw new BusinessException("Format periode harus yyyy-MM.");
            }
        }
        final JenisTransaksi jf = jenisFilter;
        final LocalDate d = dari;
        final LocalDate s = sampai;
        final String kat = (kategori == null || kategori.isBlank()) ? null : kategori.trim();
        return repository.findAllByOrderByTanggalDescIdDesc().stream()
                .filter(t -> jf == null || t.getJenis() == jf)
                .filter(t -> kat == null || t.getKategori().equalsIgnoreCase(kat))
                .filter(t -> d == null || !t.getTanggal().isBefore(d))
                .filter(t -> s == null || !t.getTanggal().isAfter(s))
                .map(TransactionResponse::dari)
                .toList();
    }

    /**
     * Mencatat donasi (uang masuk) atau pengeluaran (uang keluar).
     * Iuran tidak dicatat di sini, melainkan otomatis saat tagihan ditandai lunas.
     */
    @Transactional
    public TransactionResponse tambah(TransactionRequest req) {
        if (req == null || req.jenis() == null) {
            throw new BusinessException("Jenis transaksi wajib diisi.");
        }
        JenisTransaksi jenis;
        try {
            jenis = JenisTransaksi.valueOf(req.jenis().trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BusinessException("Jenis transaksi tidak dikenal.");
        }

        long nominal = req.nominal() == null ? 0L : req.nominal();
        if (nominal <= 0) {
            throw new BusinessException("Nominal harus lebih dari 0.");
        }
        LocalDate hariIni = LocalDate.now(clock);
        LocalDate tanggal = req.tanggal() == null ? hariIni : req.tanggal();
        if (tanggal.isAfter(hariIni)) {
            throw new BusinessException("Tanggal tidak boleh melebihi hari ini.");
        }
        String oleh = validator.pencatat(req.dicatatOleh());
        String teks = validator.nonBlank(req.keterangan(),
                jenis == JenisTransaksi.MASUK ? "Nama donatur wajib diisi." : "Keperluan wajib diisi.");
        if (teks.length() > 200) {
            throw new BusinessException("Keterangan terlalu panjang (maksimal 200 karakter).");
        }
        String bukti = validator.kosongJadiNull(req.bukti(), 500, "Bukti terlalu panjang (maksimal 500 karakter).");

        String kategori;
        String keterangan;
        if (jenis == JenisTransaksi.MASUK) {
            kategori = "Donasi";
            keterangan = "Donasi " + teks;
        } else {
            kategori = req.kategori() == null ? "" : req.kategori().trim();
            if (!props.getKategoriPengeluaran().contains(kategori)) {
                throw new BusinessException("Kategori pengeluaran tidak valid.");
            }
            keterangan = teks;
            long saldoSekarang = saldo();
            if (nominal > saldoSekarang) {
                throw new BusinessException("Pengeluaran melebihi saldo kas (" + Indo.rupiah(saldoSekarang)
                        + "). Transaksi ditolak.");
            }
        }

        CashTransaction t = repository.save(new CashTransaction(jenis, kategori, keterangan, nominal,
                tanggal, oleh, bukti, LocalDateTime.now(clock)));
        activityLog.catat(jenis == JenisTransaksi.MASUK ? "Donasi ditambahkan" : "Pengeluaran dicatat",
                teks + " — " + Indo.rupiah(nominal), oleh);
        return TransactionResponse.dari(t);
    }
}
