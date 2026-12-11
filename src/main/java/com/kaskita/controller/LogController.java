package com.kaskita.controller;

import com.kaskita.dto.LogResponse;
import com.kaskita.service.ActivityLogService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Khusus admin (diatur di SecurityConfig). */
@RestController
@RequestMapping("/api/log")
public class LogController {

    private final ActivityLogService service;

    public LogController(ActivityLogService service) {
        this.service = service;
    }

    @GetMapping
    public List<LogResponse> daftar() {
        return service.daftar();
    }
}
