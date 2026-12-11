package com.kaskita.dto;

import java.time.LocalDate;

public record DueResponse(Long id, Long memberId, String nama, String nim, String periode, String periodeLabel,
                          long nominal, String status, LocalDate tanggalBayar, LocalDate jatuhTempo, String dicatatOleh) {}
