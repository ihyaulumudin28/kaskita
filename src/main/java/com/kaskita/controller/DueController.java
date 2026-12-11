package com.kaskita.controller;

import com.kaskita.dto.DueResponse;
import com.kaskita.dto.LunasRequest;
import com.kaskita.dto.PeriodeOption;
import com.kaskita.dto.PeriodeRequest;
import com.kaskita.service.DueService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/iuran")
public class DueController {

    private final DueService service;

    public DueController(DueService service) {
        this.service = service;
    }

    /** Dapat dibaca semua anggota (transparansi). */
    @GetMapping
    public List<DueResponse> daftar(@RequestParam(required = false) String periode) {
        return service.daftar(periode);
    }

    @GetMapping("/periode")
    public List<PeriodeOption> periode() {
        return service.daftarPeriode();
    }

    /** Khusus admin (diatur di SecurityConfig). */
    @PostMapping("/periode")
    @ResponseStatus(HttpStatus.CREATED)
    public PeriodeOption buatPeriode(@RequestBody PeriodeRequest request) {
        return service.buatPeriode(request);
    }

    /** Khusus admin (diatur di SecurityConfig). */
    @PostMapping("/{id}/lunas")
    public DueResponse tandaiLunas(@PathVariable Long id, @RequestBody(required = false) LunasRequest request) {
        return service.tandaiLunas(id, request);
    }
}
