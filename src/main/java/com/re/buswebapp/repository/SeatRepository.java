package com.re.buswebapp.repository;

import com.re.buswebapp.entity.Seat;
import com.re.buswebapp.enums.SeatStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface SeatRepository extends JpaRepository<Seat, Long> {
    List<Seat> findByTripIdOrderBySeatNumberAsc(Long tripId);

    List<Seat> findByTripIdAndStatus(Long tripId, SeatStatus status);

    Optional<Seat> findByTripIdAndSeatNumber(Long tripId, String seatNumber);

    @Query("SELECT COUNT(s) FROM Seat s WHERE s.trip.id = :tripId AND s.status = 'AVAILABLE'")
    long countAvailableByTripId(@Param("tripId") Long tripId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM Seat s WHERE s.id = :id")
    Optional<Seat> findByIdWithLock(@Param("id") Long id);

    @Query("""
        SELECT s FROM Seat s
        WHERE s.status = 'PENDING'
          AND s.heldUntil IS NOT NULL
          AND s.heldUntil < :now
    """)
    List<Seat> findExpiredHeldSeats(@Param("now") LocalDateTime now);

    @Modifying
    @Query("""
        UPDATE Seat s SET s.status = 'AVAILABLE', s.heldUntil = NULL
        WHERE s.status = 'PENDING'
          AND s.heldUntil IS NOT NULL
          AND s.heldUntil < :now
    """)
    int releaseExpiredSeats(@Param("now") LocalDateTime now);
}
