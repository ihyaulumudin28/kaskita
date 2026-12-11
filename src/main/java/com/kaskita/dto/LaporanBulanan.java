package com.kaskita.dto;

public record LaporanBulanan(String periode, String label, long pemasukan, long pengeluaran, long saldoAkhir, String status) {}
