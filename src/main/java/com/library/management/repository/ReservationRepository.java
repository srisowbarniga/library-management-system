package com.library.management.repository;

import com.library.management.entity.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    boolean existsByBookIdAndMemberIdAndStatus(Long bookId, Long memberId, String status);

    List<Reservation> findByBookIdAndStatusOrderByIdAsc(Long bookId, String status);

    List<Reservation> findByMemberIdAndStatusOrderByIdAsc(Long memberId, String status);

    List<Reservation> findByStatusOrderByIdAsc(String status);

    List<Reservation> findByBookIdInAndStatus(Collection<Long> bookIds, String status);
}
