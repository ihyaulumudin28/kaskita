package com.kaskita.repository;

import com.kaskita.model.Member;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MemberRepository extends JpaRepository<Member, Long> {

    List<Member> findAllByOrderByNamaAsc();

    List<Member> findByActiveTrueOrderByNamaAsc();

    boolean existsByNim(String nim);

    Optional<Member> findByNim(String nim);

    long countByActiveTrue();
}
