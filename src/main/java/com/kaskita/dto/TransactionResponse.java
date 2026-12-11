package com.kaskita.dto;

import com.kaskita.model.CashTransaction;

import java.time.LocalDate;

public record TransactionResponse(Long id, String jenis, String kategori, String keterangan, long nominal,
                                  LocalDate tanggal, String dicatatOleh, String bukti) {

    public static TransactionResponse dari(CashTransaction t) {
        return new TransactionResponse(t.getId(), t.getJenis().name(), t.getKategori(), t.getKeterangan(),
                t.getNominal(), t.getTanggal(), t.getDicatatOleh(), t.getBukti());
    }
}
