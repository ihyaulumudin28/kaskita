package com.kaskita.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.LocalDate;

/** Tagihan iuran: satu baris per anggota per periode (bulan). */
@Entity
@Table(name = "dues", uniqueConstraints = @UniqueConstraint(columnNames = {"member_id", "periode"}))
public class Due {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "member_id")
    private Member member;

    /** Format yyyy-MM, misalnya 2026-12. */
    @Column(nullable = false, length = 7)
    private String periode;

    @Column(nullable = false)
    private long nominal;

    /** Kosong berarti belum lunas. */
    @Column(name = "tanggal_bayar")
    private LocalDate tanggalBayar;

    @Column(name = "dicatat_oleh", length = 60)
    private String dicatatOleh;

    protected Due() {
    }

    public Due(Member member, String periode, long nominal) {
        this.member = member;
        this.periode = periode;
        this.nominal = nominal;
    }

    public Long getId() { return id; }
    public Member getMember() { return member; }
    public String getPeriode() { return periode; }
    public long getNominal() { return nominal; }
    public LocalDate getTanggalBayar() { return tanggalBayar; }
    public void setTanggalBayar(LocalDate tanggalBayar) { this.tanggalBayar = tanggalBayar; }
    public String getDicatatOleh() { return dicatatOleh; }
    public void setDicatatOleh(String dicatatOleh) { this.dicatatOleh = dicatatOleh; }
}
