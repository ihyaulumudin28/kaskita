package com.kaskita.controller;

import com.kaskita.dto.MemberRequest;
import com.kaskita.dto.MemberResponse;
import com.kaskita.dto.StatusRequest;
import com.kaskita.exception.BusinessException;
import com.kaskita.service.MemberService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Seluruh endpoint ini khusus admin (diatur di SecurityConfig). */
@RestController
@RequestMapping("/api/anggota")
public class MemberController {

    private final MemberService service;

    public MemberController(MemberService service) {
        this.service = service;
    }

    @GetMapping
    public List<MemberResponse> daftar() {
        return service.daftar();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MemberResponse tambah(@RequestBody MemberRequest request) {
        return service.tambah(request);
    }

    @PutMapping("/{id}")
    public MemberResponse ubah(@PathVariable Long id, @RequestBody MemberRequest request) {
        return service.ubah(id, request);
    }

    @PatchMapping("/{id}/status")
    public MemberResponse ubahStatus(@PathVariable Long id, @RequestBody StatusRequest request) {
        if (request == null || request.active() == null) {
            throw new BusinessException("Status wajib diisi.");
        }
        return service.ubahStatus(id, request.active());
    }
}
