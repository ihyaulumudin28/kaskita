package com.kaskita.service;

import com.kaskita.config.KasKitaProperties;
import com.kaskita.dto.MemberRequest;
import com.kaskita.dto.MemberResponse;
import com.kaskita.exception.BusinessException;
import com.kaskita.exception.ResourceNotFoundException;
import com.kaskita.model.AppUser;
import com.kaskita.model.Due;
import com.kaskita.model.Member;
import com.kaskita.model.Role;
import com.kaskita.repository.AppUserRepository;
import com.kaskita.repository.DueRepository;
import com.kaskita.repository.MemberRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.YearMonth;
import java.util.List;

/** Kelola anggota. Setiap anggota otomatis punya akun login (username = NIM). */
@Service
public class MemberService {

    private final MemberRepository memberRepository;
    private final AppUserRepository userRepository;
    private final DueRepository dueRepository;
    private final KasKitaProperties props;
    private final PasswordEncoder passwordEncoder;
    private final InputValidator validator;
    private final ActivityLogService activityLog;
    private final Clock clock;

    public MemberService(MemberRepository memberRepository, AppUserRepository userRepository,
                         DueRepository dueRepository, KasKitaProperties props, PasswordEncoder passwordEncoder,
                         InputValidator validator, ActivityLogService activityLog, Clock clock) {
        this.memberRepository = memberRepository;
        this.userRepository = userRepository;
        this.dueRepository = dueRepository;
        this.props = props;
        this.passwordEncoder = passwordEncoder;
        this.validator = validator;
        this.activityLog = activityLog;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<MemberResponse> daftar() {
        return memberRepository.findAllByOrderByNamaAsc().stream().map(MemberResponse::dari).toList();
    }

    @Transactional
    public MemberResponse tambah(MemberRequest req) {
        String nama = validator.nonBlank(req == null ? null : req.nama(), "Nama wajib diisi.");
        String nim = validator.nonBlank(req.nim(), "NIM wajib diisi.");
        if (nama.length() > 120) {
            throw new BusinessException("Nama terlalu panjang.");
        }
        if (memberRepository.existsByNim(nim) || userRepository.findByUsername(nim).isPresent()) {
            throw new BusinessException("NIM sudah terdaftar.");
        }
        Member member = memberRepository.save(new Member(nama, nim));
        userRepository.save(new AppUser(nim, passwordEncoder.encode(props.getDefaultMemberPassword()),
                nama, Role.ANGGOTA, true, member.getId()));

        // Jika tagihan bulan berjalan sudah dibuat, anggota baru langsung ikut ditagih.
        String periodeIni = YearMonth.now(clock).toString();
        if (dueRepository.countByPeriode(periodeIni) > 0) {
            dueRepository.save(new Due(member, periodeIni, props.getNominalIuran()));
        }
        activityLog.catat("Anggota ditambahkan", nama + " (" + nim + ")", activityLog.pelakuSaatIni());
        return MemberResponse.dari(member);
    }

    @Transactional
    public MemberResponse ubah(Long id, MemberRequest req) {
        Member member = memberRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Anggota tidak ditemukan."));
        String nama = validator.nonBlank(req == null ? null : req.nama(), "Nama wajib diisi.");
        String nim = validator.nonBlank(req.nim(), "NIM wajib diisi.");
        if (nama.length() > 120) {
            throw new BusinessException("Nama terlalu panjang.");
        }
        String nimLama = member.getNim();
        if (!nim.equals(nimLama)
                && (memberRepository.existsByNim(nim) || userRepository.findByUsername(nim).isPresent())) {
            throw new BusinessException("NIM sudah terdaftar.");
        }
        member.setNama(nama);
        member.setNim(nim);
        memberRepository.save(member);

        userRepository.findByMemberId(id).ifPresent(u -> {
            u.setDisplayName(nama);
            if (u.getUsername().equals(nimLama)) {
                u.setUsername(nim);
            }
            userRepository.save(u);
        });
        activityLog.catat("Data anggota diubah", nama + " (" + nim + ") diperbarui", activityLog.pelakuSaatIni());
        return MemberResponse.dari(member);
    }

    @Transactional
    public MemberResponse ubahStatus(Long id, boolean aktif) {
        Member member = memberRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Anggota tidak ditemukan."));
        member.setActive(aktif);
        memberRepository.save(member);
        userRepository.findByMemberId(id).ifPresent(u -> {
            u.setEnabled(aktif);
            userRepository.save(u);
        });
        activityLog.catat(aktif ? "Anggota diaktifkan" : "Anggota dinonaktifkan",
                member.getNama() + " (" + member.getNim() + ")", activityLog.pelakuSaatIni());
        return MemberResponse.dari(member);
    }
}
