package com.re.buswebapp.repository;

import com.re.buswebapp.entity.Trip;
import com.re.buswebapp.enums.TripStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TripRepository extends JpaRepository<Trip, Long> {
    @Query("""
        SELECT t FROM Trip t
        JOIN FETCH t.route r
        JOIN FETCH r.origin
        JOIN FETCH r.destination
        JOIN FETCH t.bus
        WHERE r.origin.id = :originId
          AND r.destination.id = :destinationId
          AND t.departureTime BETWEEN :startOfDay AND :endOfDay
          AND t.status = 'SCHEDULED'
        ORDER BY t.departureTime ASC
    """)
    List<Trip> findAvailableTrips(
            @Param("originId")      Long originId,
            @Param("destinationId") Long destinationId,
            @Param("startOfDay")    LocalDateTime startOfDay,
            @Param("endOfDay")      LocalDateTime endOfDay
    );

    @Query("""
        SELECT t FROM Trip t
        JOIN FETCH t.route r
        JOIN FETCH r.origin
        JOIN FETCH r.destination
        JOIN FETCH t.bus
        WHERE t.id = :id
    """)
    Optional<Trip> findByIdWithDetails(@Param("id") Long id);

    List<Trip> findByStatus(TripStatus status);
}