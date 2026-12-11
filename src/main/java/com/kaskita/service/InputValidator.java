package com.kaskita.service;

import com.kaskita.config.KasKitaProperties;
import com.kaskita.exception.BusinessException;
import org.springframework.stereotype.Component;

/** Pemeriksaan input yang dipakai bersama oleh beberapa service. */
@Component
public class InputValidator {

    private final KasKitaProperties props;

    public InputValidator(KasKitaProperties props) {
        this.props = props;
    }

    public String nonBlank(String nilai, String pesan) {
        if (nilai == null || nilai.trim().isEmpty()) {
            throw new BusinessException(pesan);
        }
        return nilai.trim();
    }

    /** Memastikan nama pencatat termasuk daftar yang diizinkan (kaskita.pencatat). */
    public String pencatat(String nilai) {
        String nama = nonBlank(nilai, "Pilih nama pencatat.");
        for (String p : props.getPencatat()) {
            if (p.equalsIgnoreCase(nama)) {
                return p;
            }
        }
        throw new BusinessException("Nama pencatat tidak dikenal.");
    }

    public String kosongJadiNull(String nilai, int panjangMaks, String pesanTerlalu) {
        if (nilai == null || nilai.trim().isEmpty()) {
            return null;
        }
        String hasil = nilai.trim();
        if (hasil.length() > panjangMaks) {
            throw new BusinessException(pesanTerlalu);
        }
        return hasil;
    }
}
