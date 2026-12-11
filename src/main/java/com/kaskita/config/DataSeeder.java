package com.kaskita.config;

import com.kaskita.model.ActivityLog;
import com.kaskita.model.AppUser;
import com.kaskita.model.CashTransaction;
import com.kaskita.model.Due;
import com.kaskita.model.JenisTransaksi;
import com.kaskita.model.Member;
import com.kaskita.model.Role;
import com.kaskita.repository.ActivityLogRepository;
import com.kaskita.repository.AppUserRepository;
import com.kaskita.repository.CashTransactionRepository;
import com.kaskita.repository.DueRepository;
import com.kaskita.repository.MemberRepository;
import com.kaskita.util.Indo;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

/**
 * Mengisi data awal saat aplikasi pertama kali dijalankan:
 *  - akun admin (selalu dibuat bila belum ada);
 *  - data contoh 12 anggota dan transaksi 4 bulan terakhir (hanya jika kaskita.seed-demo-data=true).
 * Tanggal data contoh dihitung relatif terhadap hari ini, sehingga tampilan selalu terasa "hidup".
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private static final String[][] ANGGOTA = {
            {"Alya Rahmadani", "231011001"}, {"Bagas Pratama", "231011008"}, {"Citra Lestari", "231011014"},
            {"Dimas Saputra", "231011019"}, {"Eka Nuraini", "231011023"}, {"Fajar Nugroho", "231011027"},
            {"Gita Maharani", "231011031"}, {"Hafiz Ramadhan", "231011036"}, {"Intan Permata", "231011042"},
            {"Joko Wibowo", "231011045"}, {"Kirana Putri", "231011049"}, {"Lukman Hakim", "231011053"}
    };

    private final KasKitaProperties props;
    private final PasswordEncoder passwordEncoder;
    private final AppUserRepository userRepository;
    private final MemberRepository memberRepository;
    private final DueRepository dueRepository;
    private final CashTransactionRepository transactionRepository;
    private final ActivityLogRepository logRepository;
    private final Clock clock;

    public DataSeeder(KasKitaProperties props, PasswordEncoder passwordEncoder, AppUserRepository userRepository,
                      MemberRepository memberRepository, DueRepository dueRepository,
                      CashTransactionRepository transactionRepository, ActivityLogRepository logRepository,
                      Clock clock) {
        this.props = props;
        this.passwordEncoder = passwordEncoder;
        this.userRepository = userRepository;
        this.memberRepository = memberRepository;
        this.dueRepository = dueRepository;
        this.transactionRepository = transactionRepository;
        this.logRepository = logRepository;
        this.clock = clock;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.findByUsername(props.getAdminUsername()).isEmpty()) {
            userRepository.save(new AppUser(props.getAdminUsername(),
                    passwordEncoder.encode(props.getAdminPassword()),
                    props.getAdminDisplayName(), Role.ADMIN, true, null));
        }
        if (props.isSeedDemoData() && memberRepository.count() == 0) {
            isiDataContoh();
        }
    }

    private LocalDate hari(YearMonth ym, int tanggal) {
        LocalDate hariIni = LocalDate.now(clock);
        int maks = ym.equals(YearMonth.from(hariIni)) ? hariIni.getDayOfMonth() : ym.lengthOfMonth();
        return ym.atDay(Math.max(1, Math.min(tanggal, maks)));
    }

    private String pencatat(int urutan) {
        List<String> daftar = props.getPencatat();
        return daftar.get(urutan % daftar.size());
    }

    private void isiDataContoh() {
        YearMonth m0 = YearMonth.now(clock);
        LocalDateTime sekarang = LocalDateTime.now(clock);

        // Anggota dan akun login (anggota ke-0 memakai akun demo, lainnya username = NIM)
        List<Member> anggota = new ArrayList<>();
        for (int i = 0; i < ANGGOTA.length; i++) {
            Member m = memberRepository.save(new Member(ANGGOTA[i][0], ANGGOTA[i][1]));
            anggota.add(m);
            String username = (i == 0) ? props.getDemoMemberUsername() : m.getNim();
            String password = (i == 0) ? props.getDemoMemberPassword() : props.getDefaultMemberPassword();
            userRepository.save(new AppUser(username, passwordEncoder.encode(password), m.getNama(),
                    Role.ANGGOTA, true, m.getId()));
        }

        // Tagihan 4 bulan terakhir
        for (int selisih = 3; selisih >= 0; selisih--) {
            YearMonth ym = m0.minusMonths(selisih);
            for (int i = 0; i < anggota.size(); i++) {
                Due due = dueRepository.save(new Due(anggota.get(i), ym.toString(), props.getNominalIuran()));
                if (sudahBayar(selisih, i)) {
                    int tgl = (selisih == 0) ? tanggalBayarBulanIni(i) : 3 + (i * 2) % 22;
                    String oleh = (selisih == 0 && i == 9) ? pencatat(0) : (selisih == 0 && i == 6) ? pencatat(1) : pencatat(i);
                    bayar(due, ym, hari(ym, tgl), oleh);
                }
            }
        }

        // Donasi dan pengeluaran (total per bulan sesuai desain: 600/200, 800/300, 500/250, 800/400 ribu)
        YearMonth m3 = m0.minusMonths(3);
        YearMonth m2 = m0.minusMonths(2);
        YearMonth m1 = m0.minusMonths(1);
        tambahTx(JenisTransaksi.MASUK, "Donasi", "Donasi Kak Fikri (Alumni 2019)", 480000, hari(m3, 10), pencatat(0));
        tambahTx(JenisTransaksi.KELUAR, "Perlengkapan", "Pembelian perlengkapan sekretariat", 200000, hari(m3, 18), pencatat(1));
        tambahTx(JenisTransaksi.MASUK, "Donasi", "Donasi Alumni Angkatan 2020", 680000, hari(m2, 12), pencatat(1));
        tambahTx(JenisTransaksi.KELUAR, "Acara", "Dana kegiatan bakti sosial", 300000, hari(m2, 20), pencatat(0));
        tambahTx(JenisTransaksi.MASUK, "Donasi", "Donasi Kak Dewi (Alumni 2021)", 410000, hari(m1, 9), pencatat(0));
        tambahTx(JenisTransaksi.KELUAR, "Konsumsi", "Konsumsi rapat bulanan", 250000, hari(m1, 16), pencatat(1));
        tambahTx(JenisTransaksi.MASUK, "Donasi", "Donasi Kak Rendra (Alumni 2022)", 500000, hari(m0, 14), pencatat(0));
        tambahTx(JenisTransaksi.MASUK, "Donasi", "Donasi Teh Salsabila (Senior)", 230000, hari(m0, 6), pencatat(1));
        tambahTx(JenisTransaksi.KELUAR, "Konsumsi", "Konsumsi rapat evaluasi", 250000, hari(m0, 16), pencatat(1));
        tambahTx(JenisTransaksi.KELUAR, "Perlengkapan", "Cetak spanduk dan ID card", 150000, hari(m0, 11), pencatat(0));

        // Log aktivitas contoh
        String bulanIni = Indo.bulanTahun(m0);
        tambahLog("Iuran ditandai lunas", "Joko Wibowo — Periode " + bulanIni, pencatat(0), sekarang.minusHours(2));
        tambahLog("Pengeluaran dicatat", "Konsumsi rapat evaluasi — Rp250.000", pencatat(1), sekarang.minusHours(9));
        tambahLog("Donasi ditambahkan", "Kak Rendra (Alumni 2022) — Rp500.000", pencatat(0), sekarang.minusDays(1));
        tambahLog("Data anggota diubah", "Nomor induk Gita Maharani diperbarui", pencatat(0), sekarang.minusDays(2));
        tambahLog("Periode iuran dibuat", "Periode " + bulanIni + " — 12 tagihan", pencatat(0), sekarang.minusDays(3));
    }

    /** Bulan lalu: 3 anggota belum bayar (Bagas, Fajar, Lukman). Bulan ini: 7 anggota sudah bayar. */
    private boolean sudahBayar(int selisihBulan, int indeksAnggota) {
        if (selisihBulan >= 2) {
            return true;
        }
        if (selisihBulan == 1) {
            return indeksAnggota != 1 && indeksAnggota != 5 && indeksAnggota != 11;
        }
        return indeksAnggota == 0 || indeksAnggota == 2 || indeksAnggota == 4 || indeksAnggota == 6
                || indeksAnggota == 8 || indeksAnggota == 9 || indeksAnggota == 10;
    }

    private int tanggalBayarBulanIni(int indeksAnggota) {
        return switch (indeksAnggota) {
            case 0 -> 12;
            case 2 -> 8;
            case 4 -> 4;
            case 6 -> 15;
            case 8 -> 2;
            case 9 -> 17;
            default -> 10;
        };
    }

    private void bayar(Due due, YearMonth ym, LocalDate tanggal, String oleh) {
        due.setTanggalBayar(tanggal);
        due.setDicatatOleh(oleh);
        dueRepository.save(due);
        tambahTx(JenisTransaksi.MASUK, "Iuran", "Iuran " + Indo.bulan(ym.getMonthValue()) + " — " + due.getMember().getNama(),
                due.getNominal(), tanggal, oleh);
    }

    private void tambahTx(JenisTransaksi jenis, String kategori, String keterangan, long nominal, LocalDate tanggal, String oleh) {
        transactionRepository.save(new CashTransaction(jenis, kategori, keterangan, nominal, tanggal, oleh, null,
                LocalDateTime.now(clock)));
    }

    private void tambahLog(String aksi, String detail, String oleh, LocalDateTime waktu) {
        logRepository.save(new ActivityLog(aksi, detail, oleh, waktu));
    }
}
