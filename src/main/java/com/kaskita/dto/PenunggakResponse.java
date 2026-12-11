package com.kaskita.dto;

import java.util.List;

public record PenunggakResponse(Long memberId, String nama, String nim, String initials, int jumlahBulan, long total,
                               List<String> periode, long hariTerlambat) {}
