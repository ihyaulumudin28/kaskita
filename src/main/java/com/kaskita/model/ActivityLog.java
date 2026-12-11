package com.kaskita.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/** Jejak perubahan data: siapa melakukan apa dan kapan. */
@Entity
@Table(name = "activity_logs")
public class ActivityLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String aksi;

    @Column(nullable = false, length = 500)
    private String detail;

    @Column(nullable = false, length = 120)
    private String oleh;

    @Column(nullable = false)
    private LocalDateTime waktu;

    protected ActivityLog() {
    }

    public ActivityLog(String aksi, String detail, String oleh, LocalDateTime waktu) {
        this.aksi = aksi;
        this.detail = detail;
        this.oleh = oleh;
        this.waktu = waktu;
    }

    public Long getId() { return id; }
    public String getAksi() { return aksi; }
    public String getDetail() { return detail; }
    public String getOleh() { return oleh; }
    public LocalDateTime getWaktu() { return waktu; }
}
