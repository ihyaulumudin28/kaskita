package com.kaskita.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/** Nilai-nilai dari application.properties yang berawalan "kaskita.". */
@Component
@ConfigurationProperties(prefix = "kaskita")
public class KasKitaProperties {

    private long nominalIuran = 10000;
    private int jatuhTempoHari = 28;
    private List<String> pencatat = new ArrayList<>(List.of("Raka", "Nadia"));
    private List<String> kategoriPengeluaran = new ArrayList<>(List.of("Konsumsi", "Perlengkapan", "Acara", "Lain-lain"));
    private String adminUsername = "admin";
    private String adminPassword = "admin123";
    private String adminDisplayName = "Raka Pratama";
    private String defaultMemberPassword = "kaskita123";
    private boolean seedDemoData = true;
    private boolean demoMode = true;
    private String demoMemberUsername = "anggota";
    private String demoMemberPassword = "anggota123";

    public long getNominalIuran() { return nominalIuran; }
    public void setNominalIuran(long nominalIuran) { this.nominalIuran = nominalIuran; }
    public int getJatuhTempoHari() { return jatuhTempoHari; }
    public void setJatuhTempoHari(int jatuhTempoHari) { this.jatuhTempoHari = jatuhTempoHari; }
    public List<String> getPencatat() { return pencatat; }
    public void setPencatat(List<String> pencatat) { this.pencatat = pencatat; }
    public List<String> getKategoriPengeluaran() { return kategoriPengeluaran; }
    public void setKategoriPengeluaran(List<String> kategoriPengeluaran) { this.kategoriPengeluaran = kategoriPengeluaran; }
    public String getAdminUsername() { return adminUsername; }
    public void setAdminUsername(String adminUsername) { this.adminUsername = adminUsername; }
    public String getAdminPassword() { return adminPassword; }
    public void setAdminPassword(String adminPassword) { this.adminPassword = adminPassword; }
    public String getAdminDisplayName() { return adminDisplayName; }
    public void setAdminDisplayName(String adminDisplayName) { this.adminDisplayName = adminDisplayName; }
    public String getDefaultMemberPassword() { return defaultMemberPassword; }
    public void setDefaultMemberPassword(String defaultMemberPassword) { this.defaultMemberPassword = defaultMemberPassword; }
    public boolean isSeedDemoData() { return seedDemoData; }
    public void setSeedDemoData(boolean seedDemoData) { this.seedDemoData = seedDemoData; }
    public boolean isDemoMode() { return demoMode; }
    public void setDemoMode(boolean demoMode) { this.demoMode = demoMode; }
    public String getDemoMemberUsername() { return demoMemberUsername; }
    public void setDemoMemberUsername(String demoMemberUsername) { this.demoMemberUsername = demoMemberUsername; }
    public String getDemoMemberPassword() { return demoMemberPassword; }
    public void setDemoMemberPassword(String demoMemberPassword) { this.demoMemberPassword = demoMemberPassword; }
}
