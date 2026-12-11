package com.kaskita.service;

import com.kaskita.dto.LogResponse;
import com.kaskita.model.ActivityLog;
import com.kaskita.repository.ActivityLogRepository;
import com.kaskita.repository.AppUserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

/** Mencatat dan menampilkan log aktivitas (jejak perubahan data). */
@Service
public class ActivityLogService {

    private final ActivityLogRepository repository;
    private final AppUserRepository userRepository;
    private final Clock clock;

    public ActivityLogService(ActivityLogRepository repository, AppUserRepository userRepository, Clock clock) {
        this.repository = repository;
        this.userRepository = userRepository;
        this.clock = clock;
    }

    public void catat(String aksi, String detail, String oleh) {
        String d = detail.length() > 480 ? detail.substring(0, 480) : detail;
        repository.save(new ActivityLog(aksi, d, oleh, LocalDateTime.now(clock)));
    }

    /** Nama akun yang sedang login, atau "Sistem" bila tidak ada (misalnya saat pengisian data awal). */
    public String pelakuSaatIni() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName() == null) {
            return "Sistem";
        }
        return userRepository.findByUsername(auth.getName())
                .map(u -> u.getDisplayName())
                .orElse("Sistem");
    }

    @Transactional(readOnly = true)
    public List<LogResponse> daftar() {
        return repository.findTop100ByOrderByWaktuDescIdDesc().stream().map(LogResponse::dari).toList();
    }
}
