package com.kaskita.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** Satu mutasi kas (uang masuk atau keluar). Saldo dihitung dari seluruh baris ini. */
@Entity
@Table(name = "cash_transactions")
public class CashTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private JenisTransaksi jenis;

    @Column(nullable = false, length = 40)
    private String kategori;

    @Column(nullable = false, length = 255)
    private String keterangan;

    @Column(nullable = false)
    private long nominal;

    @Column(nullable = false)
    private LocalDate tanggal;

    @Column(name = "dicatat_oleh", nullable = false, length = 60)
    private String dicatatOleh;

    @Column(length = 500)
    private String bukti;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    protected CashTransaction() {
    }

    public CashTransaction(JenisTransaksi jenis, String kategori, String keterangan, long nominal,
                           LocalDate tanggal, String dicatatOleh, String bukti, LocalDateTime createdAt) {
        this.jenis = jenis;
        this.kategori = kategori;
        this.keterangan = keterangan;
        this.nominal = nominal;
        this.tanggal = tanggal;
        this.dicatatOleh = dicatatOleh;
        this.bukti = bukti;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public JenisTransaksi getJenis() { return jenis; }
    public String getKategori() { return kategori; }
    public String getKeterangan() { return keterangan; }
    public long getNominal() { return nominal; }
    public LocalDate getTanggal() { return tanggal; }
    public String getDicatatOleh() { return dicatatOleh; }
    public String getBukti() { return bukti; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
