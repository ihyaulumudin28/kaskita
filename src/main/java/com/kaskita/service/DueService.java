package com.kaskita.service;

import com.kaskita.config.KasKitaProperties;
import com.kaskita.dto.DueResponse;
import com.kaskita.dto.LunasRequest;
import com.kaskita.dto.PeriodeOption;
import com.kaskita.dto.PeriodeRequest;
import com.kaskita.exception.BusinessException;
import com.kaskita.exception.ResourceNotFoundException;
import com.kaskita.model.CashTransaction;
import com.kaskita.model.Due;
import com.kaskita.model.JenisTransaksi;
import com.kaskita.model.Member;
import com.kaskita.repository.CashTransactionRepository;
import com.kaskita.repository.DueRepository;
import com.kaskita.repository.MemberRepository;
import com.kaskita.util.Indo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/** Tagihan iuran bulanan: membuat periode dan menandai lunas. */
@Service
public class DueService {

    private final DueRepository dueRepository;
    private final MemberRepository memberRepository;
    private final CashTransactionRepository transactionRepository;
    private final IuranRules rules;
    private final KasKitaProperties props;
    private final InputValidator validator;
    private final ActivityLogService activityLog;
    private final Clock clock;

    public DueService(DueRepository dueRepository, MemberRepository memberRepository,
                      CashTransactionRepository transactionRepository, IuranRules rules,
                      KasKitaProperties props, InputValidator validator,
                      ActivityLogService activityLog, Clock clock) {
        this.dueRepository = dueRepository;
        this.memberRepository = memberRepository;
        this.transactionRepository = transactionRepository;
        this.rules = rules;
        this.props = props;
        this.validator = validator;
        this.activityLog = activityLog;
        this.clock = clock;
    }

    private YearMonth bulanIni() {
        return YearMonth.now(clock);
    }

    private YearMonth parsePeriode(String periode) {
        try {
            return YearMonth.parse(periode.trim());
        } catch (DateTimeException | NullPointerException e) {
            throw new BusinessException("Format periode harus yyyy-MM, misalnya 2026-12.");
        }
    }

    /** Daftar periode: semua yang sudah dibuat ditambah bulan berjalan (walau belum dibuat). */
    @Transactional(readOnly = true)
    public List<PeriodeOption> daftarPeriode() {
        Set<String> dibuat = new LinkedHashSet<>(dueRepository.findAllPeriode());
        String sekarang = bulanIni().toString();
        TreeSet<String> semua = new TreeSet<>(Collections.reverseOrder());
        semua.addAll(dibuat);
        semua.add(sekarang);
        return semua.stream()
                .map(p -> new PeriodeOption(p, Indo.bulanTahun(YearMonth.parse(p)), dibuat.contains(p), p.equals(sekarang)))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<DueResponse> daftar(String periode) {
        String p = (periode == null || periode.isBlank()) ? bulanIni().toString() : parsePeriode(periode).toString();
        return dueRepository.findByPeriode(p).stream().map(this::keResponse).toList();
    }

    @Transactional
    public PeriodeOption buatPeriode(PeriodeRequest req) {
        if (req == null || req.periode() == null || req.periode().isBlank()) {
            throw new BusinessException("Pilih periode iuran.");
        }
        YearMonth ym = parsePeriode(req.periode());
        if (ym.isAfter(bulanIni().plusMonths(2))) {
            throw new BusinessException("Periode terlalu jauh ke depan.");
        }
        String p = ym.toString();
        String label = Indo.bulanTahun(ym);

        List<Member> aktif = memberRepository.findByActiveTrueOrderByNamaAsc();
        if (aktif.isEmpty()) {
            throw new BusinessException("Belum ada anggota aktif. Tambahkan anggota terlebih dahulu.");
        }
        int dibuat = 0;
        for (Member m : aktif) {
            if (!dueRepository.existsByMemberAndPeriode(m, p)) {
                dueRepository.save(new Due(m, p, props.getNominalIuran()));
                dibuat++;
            }
        }
        if (dibuat == 0) {
            throw new BusinessException("Tagihan periode " + label + " sudah dibuat.");
        }
        activityLog.catat("Periode iuran dibuat", "Periode " + label + " — " + dibuat + " tagihan",
                activityLog.pelakuSaatIni());
        return new PeriodeOption(p, label, true, p.equals(bulanIni().toString()));
    }

    /** Menandai lunas, dan otomatis mencatat satu pemasukan "Iuran" sehingga saldo bertambah. */
    @Transactional
    public DueResponse tandaiLunas(Long id, LunasRequest req) {
        Due due = dueRepository.findDetail(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tagihan tidak ditemukan."));
        if (due.getTanggalBayar() != null) {
            throw new BusinessException("Iuran ini sudah lunas.");
        }
        LocalDate hariIni = LocalDate.now(clock);
        LocalDate tanggal = (req == null || req.tanggalBayar() == null) ? hariIni : req.tanggalBayar();
        if (tanggal.isAfter(hariIni)) {
            throw new BusinessException("Tanggal bayar tidak boleh melebihi hari ini.");
        }
        String oleh = validator.pencatat(req == null ? null : req.dicatatOleh());

        due.setTanggalBayar(tanggal);
        due.setDicatatOleh(oleh);
        dueRepository.save(due);

        YearMonth ym = YearMonth.parse(due.getPeriode());
        String nama = due.getMember().getNama();
        transactionRepository.save(new CashTransaction(JenisTransaksi.MASUK, "Iuran",
                "Iuran " + Indo.bulan(ym.getMonthValue()) + " — " + nama, due.getNominal(),
                tanggal, oleh, null, LocalDateTime.now(clock)));
        activityLog.catat("Iuran ditandai lunas", nama + " — Periode " + Indo.bulanTahun(ym), oleh);
        return keResponse(due);
    }

    private DueResponse keResponse(Due d) {
        Member m = d.getMember();
        YearMonth ym = YearMonth.parse(d.getPeriode());
        return new DueResponse(d.getId(), m.getId(), m.getNama(), m.getNim(), d.getPeriode(),
                Indo.bulanTahun(ym), d.getNominal(), rules.status(d).name(), d.getTanggalBayar(),
                rules.jatuhTempo(d.getPeriode()), d.getDicatatOleh());
    }
}
