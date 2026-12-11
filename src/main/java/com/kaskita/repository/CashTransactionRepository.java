package com.kaskita.repository;

import com.kaskita.model.CashTransaction;
import com.kaskita.model.JenisTransaksi;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface CashTransactionRepository extends JpaRepository<CashTransaction, Long> {

    @Query("select coalesce(sum(t.nominal), 0L) from CashTransaction t where t.jenis = :jenis")
    Long totalByJenis(@Param("jenis") JenisTransaksi jenis);

    @Query("select coalesce(sum(t.nominal), 0L) from CashTransaction t "
            + "where t.jenis = :jenis and t.tanggal between :dari and :sampai")
    Long totalByJenisAntara(@Param("jenis") JenisTransaksi jenis,
                            @Param("dari") LocalDate dari, @Param("sampai") LocalDate sampai);

    @Query("select coalesce(sum(t.nominal), 0L) from CashTransaction t "
            + "where t.jenis = :jenis and t.tanggal <= :sampai")
    Long totalByJenisSampai(@Param("jenis") JenisTransaksi jenis, @Param("sampai") LocalDate sampai);

    @Query("select min(t.tanggal) from CashTransaction t")
    LocalDate tanggalTertua();

    List<CashTransaction> findAllByOrderByTanggalDescIdDesc();

    List<CashTransaction> findTop5ByOrderByTanggalDescIdDesc();
}
