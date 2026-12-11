package com.kaskita.dto;

import java.time.LocalDate;

public record TransactionRequest(String jenis, String kategori, Long nominal, LocalDate tanggal, String keterangan,
                                 String dicatatOleh, String bukti) {}
