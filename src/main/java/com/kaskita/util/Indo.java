package com.kaskita.util;

import java.time.LocalDate;
import java.time.YearMonth;

/** Fungsi bantu format bahasa Indonesia. */
public final class Indo {

    private static final String[] BULAN = {"Januari", "Februari", "Maret", "April", "Mei", "Juni",
            "Juli", "Agustus", "September", "Oktober", "November", "Desember"};
    private static final String[] BULAN_PENDEK = {"Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
            "Jul", "Agu", "Sep", "Okt", "Nov", "Des"};

    private Indo() {
    }

    public static String bulan(int nomorBulan) {
        return BULAN[nomorBulan - 1];
    }

    public static String bulanPendek(int nomorBulan) {
        return BULAN_PENDEK[nomorBulan - 1];
    }

    public static String bulanTahun(YearMonth ym) {
        return bulan(ym.getMonthValue()) + " " + ym.getYear();
    }

    public static String tanggalPanjang(LocalDate tanggal) {
        return tanggal.getDayOfMonth() + " " + bulan(tanggal.getMonthValue()) + " " + tanggal.getYear();
    }

    /** 1550000 menjadi "Rp1.550.000". */
    public static String rupiah(long nilai) {
        String angka = String.valueOf(Math.abs(nilai)).replaceAll("\\B(?=(\\d{3})+(?!\\d))", ".");
        return (nilai < 0 ? "-Rp" : "Rp") + angka;
    }

    /** "Muhammad Akmal" menjadi "MA". */
    public static String inisial(String nama) {
        if (nama == null || nama.trim().isEmpty()) {
            return "?";
        }
        String[] bagian = nama.trim().split("\\s+");
        if (bagian.length == 1) {
            String satu = bagian[0];
            return satu.substring(0, Math.min(2, satu.length())).toUpperCase();
        }
        return ("" + bagian[0].charAt(0) + bagian[1].charAt(0)).toUpperCase();
    }
}
