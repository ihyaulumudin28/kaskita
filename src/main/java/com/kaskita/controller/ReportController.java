package com.kaskita.controller;

import com.kaskita.dto.DashboardResponse;
import com.kaskita.dto.LaporanBulanan;
import com.kaskita.dto.PenunggakResponse;
import com.kaskita.dto.SaldoResponse;
import com.kaskita.service.ReportService;
import com.kaskita.service.TransactionService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class ReportController {

    private final ReportService reportService;
    private final TransactionService transactionService;

    public ReportController(ReportService reportService, TransactionService transactionService) {
        this.reportService = reportService;
        this.transactionService = transactionService;
    }

    @GetMapping("/api/dashboard")
    public DashboardResponse dashboard() {
        return reportService.dashboard();
    }

    @GetMapping("/api/saldo")
    public SaldoResponse saldo() {
        return new SaldoResponse(transactionService.saldo());
    }

    @GetMapping("/api/laporan/bulanan")
    public List<LaporanBulanan> laporanBulanan() {
        return reportService.laporanBulanan();
    }

    @GetMapping("/api/laporan/penunggak")
    public List<PenunggakResponse> penunggak() {
        return reportService.penunggak();
    }
}
