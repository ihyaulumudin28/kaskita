package com.kaskita.dto;

import java.time.LocalDate;
import java.util.List;

public record DashboardResponse(
        String periodeAktif,
        String periodeAktifLabel,
        String bulanAktifNama,
        long saldo,
        Ringkasan pemasukanBulanIni,
        Ringkasan pengeluaranBulanIni,
        StatusIuran statusIuran,
        List<ArusKas> arusKas,
        List<TransactionResponse> transaksiTerbaru) {

    /** perubahanPersen bernilai null jika bulan lalu tidak ada data pembanding. */
    public record Ringkasan(long nominal, Long perubahanPersen, String bulanLaluNama) {
    }

    public record StatusIuran(boolean periodeDibuat, int total, int lunas, int belumBayar, int terlambat,
                              int tunggakanLalu, LocalDate jatuhTempo) {
    }

    public record ArusKas(String periode, String label, long pemasukan, long pengeluaran) {
    }
}
