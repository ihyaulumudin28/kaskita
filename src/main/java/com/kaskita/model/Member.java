package com.kaskita.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Anggota organisasi. */
@Entity
@Table(name = "members")
public class Member {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String nama;

    @Column(nullable = false, unique = true, length = 40)
    private String nim;

    @Column(nullable = false)
    private boolean active = true;

    protected Member() {
    }

    public Member(String nama, String nim) {
        this.nama = nama;
        this.nim = nim;
        this.active = true;
    }

    public Long getId() { return id; }
    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }
    public String getNim() { return nim; }
    public void setNim(String nim) { this.nim = nim; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
