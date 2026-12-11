package com.kaskita.repository;

import com.kaskita.model.Due;
import com.kaskita.model.Member;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface DueRepository extends JpaRepository<Due, Long> {

    @Query("select d from Due d join fetch d.member m where d.periode = :periode order by m.nama asc")
    List<Due> findByPeriode(@Param("periode") String periode);

    @Query("select d from Due d join fetch d.member where d.id = :id")
    Optional<Due> findDetail(@Param("id") Long id);

    @Query("select d from Due d join fetch d.member m where d.tanggalBayar is null order by m.nama asc, d.periode asc")
    List<Due> findBelumLunas();

    @Query("select distinct d.periode from Due d order by d.periode desc")
    List<String> findAllPeriode();

    boolean existsByMemberAndPeriode(Member member, String periode);

    long countByPeriode(String periode);
}
