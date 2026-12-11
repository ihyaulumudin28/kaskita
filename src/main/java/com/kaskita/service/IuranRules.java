package com.kaskita.service;

import com.kaskita.config.KasKitaProperties;
import com.kaskita.model.Due;
import com.kaskita.model.StatusIuran;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDate;
import java.time.YearMonth;

/**
 * Aturan status iuran:
 *  - LUNAS         : sudah ada tanggal bayar;
 *  - BELUM_BAYAR   : belum bayar dan hari ini belum melewati jatuh tempo;
 *  - TERLAMBAT     : belum bayar dan hari ini sudah melewati jatuh tempo (default tanggal 28).
 * Status TERLAMBAT tidak disimpan, melainkan dihitung dari tanggal hari ini.
 */
@Component
public class IuranRules {

    private final KasKitaProperties props;
    private final Clock clock;

    public IuranRules(KasKitaProperties props, Clock clock) {
        this.props = props;
        this.clock = clock;
    }

    public LocalDate jatuhTempo(String periode) {
        YearMonth ym = YearMonth.parse(periode);
        return ym.atDay(Math.min(props.getJatuhTempoHari(), ym.lengthOfMonth()));
    }

    public StatusIuran status(Due due) {
        if (due.getTanggalBayar() != null) {
            return StatusIuran.LUNAS;
        }
        return LocalDate.now(clock).isAfter(jatuhTempo(due.getPeriode()))
                ? StatusIuran.TERLAMBAT
                : StatusIuran.BELUM_BAYAR;
    }
}
