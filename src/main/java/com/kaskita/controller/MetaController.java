package com.kaskita.controller;

import com.kaskita.config.KasKitaProperties;
import com.kaskita.util.Indo;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Pengaturan yang dibutuhkan frontend: nama pencatat, kategori, nominal iuran, tanggal hari ini. */
@RestController
@RequestMapping("/api/meta")
public class MetaController {

    private final KasKitaProperties props;
    private final Clock clock;

    public MetaController(KasKitaProperties props, Clock clock) {
        this.props = props;
        this.clock = clock;
    }

    @GetMapping
    public Map<String, Object> meta() {
        LocalDate hariIni = LocalDate.now(clock);
        List<String> semuaKategori = new ArrayList<>(List.of("Iuran", "Donasi"));
        semuaKategori.addAll(props.getKategoriPengeluaran());

        Map<String, Object> hasil = new LinkedHashMap<>();
        hasil.put("pencatat", props.getPencatat());
        hasil.put("kategoriPengeluaran", props.getKategoriPengeluaran());
        hasil.put("kategoriSemua", semuaKategori);
        hasil.put("nominalIuran", props.getNominalIuran());
        hasil.put("jatuhTempoHari", props.getJatuhTempoHari());
        hasil.put("hariIni", hariIni.toString());
        hasil.put("hariIniLabel", Indo.tanggalPanjang(hariIni));
        return hasil;
    }
}
