package com.kaskita.controller;

import com.kaskita.dto.TransactionRequest;
import com.kaskita.dto.TransactionResponse;
import com.kaskita.service.TransactionService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/transaksi")
public class TransactionController {

    private final TransactionService service;

    public TransactionController(TransactionService service) {
        this.service = service;
    }

    /** Riwayat kas, dapat dibaca semua anggota (transparansi). */
    @GetMapping
    public List<TransactionResponse> cari(@RequestParam(required = false) String jenis,
                                          @RequestParam(required = false) String kategori,
                                          @RequestParam(required = false) String periode) {
        return service.cari(jenis, kategori, periode);
    }

    /** Khusus admin (diatur di SecurityConfig). */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TransactionResponse tambah(@RequestBody TransactionRequest request) {
        return service.tambah(request);
    }
}
