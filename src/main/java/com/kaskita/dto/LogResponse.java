package com.kaskita.dto;

import com.kaskita.model.ActivityLog;

import java.time.LocalDateTime;

public record LogResponse(Long id, String aksi, String detail, String oleh, LocalDateTime waktu) {

    public static LogResponse dari(ActivityLog a) {
        return new LogResponse(a.getId(), a.getAksi(), a.getDetail(), a.getOleh(), a.getWaktu());
    }
}
