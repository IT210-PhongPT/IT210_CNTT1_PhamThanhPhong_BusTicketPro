package com.re.buswebapp.repository;

import com.re.buswebapp.entity.Ticket;
import com.re.buswebapp.enums.TicketStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long> {
    @Query("""
        SELECT t FROM Ticket t
        JOIN FETCH t.trip tr
        JOIN FETCH tr.route r
        JOIN FETCH r.origin
        JOIN FETCH r.destination
        JOIN FETCH tr.bus
        JOIN FETCH t.seat
        WHERE t.ticketCode = :ticketCode
    """)
    Optional<Ticket> findByTicketCodeWithDetails(@Param("ticketCode") String ticketCode);

    @Query("""
        SELECT t FROM Ticket t
        JOIN FETCH t.trip tr
        JOIN FETCH tr.route r
        JOIN FETCH r.origin
        JOIN FETCH r.destination
        JOIN FETCH tr.bus
        JOIN FETCH t.seat
        WHERE t.passengerPhone = :phone
        ORDER BY t.bookedAt DESC
    """)
    List<Ticket> findByPassengerPhoneWithDetails(@Param("phone") String phone);

    @Query("""
        SELECT t FROM Ticket t
        JOIN FETCH t.trip tr
        JOIN FETCH tr.route r
        JOIN FETCH r.origin
        JOIN FETCH r.destination
        JOIN FETCH tr.bus
        JOIN FETCH t.seat
        WHERE t.ticketCode = :ticketCode
          AND t.passengerPhone = :phone
    """)
    Optional<Ticket> findByTicketCodeAndPhone(
            @Param("ticketCode") String ticketCode,
            @Param("phone")      String phone
    );

    @Query("""
        SELECT t FROM Ticket t
        JOIN FETCH t.trip tr
        JOIN FETCH tr.route r
        JOIN FETCH r.origin
        JOIN FETCH r.destination
        JOIN FETCH tr.bus
        JOIN FETCH t.seat
        WHERE t.user.id = :userId
        ORDER BY t.bookedAt DESC
    """)
    List<Ticket> findByUserIdWithDetails(@Param("userId") Long userId);

    @Query("""
        SELECT t FROM Ticket t
        JOIN FETCH t.trip tr
        JOIN FETCH tr.route r
        JOIN FETCH r.origin
        JOIN FETCH r.destination
        JOIN FETCH tr.bus
        JOIN FETCH t.seat
        WHERE t.status = 'PENDING'
        ORDER BY t.bookedAt ASC
    """)
    List<Ticket> findAllPendingWithDetails();

    List<Ticket> findByStatus(TicketStatus status);

    boolean existsBySeatIdAndStatusIn(Long seatId, List<TicketStatus> statuses);

    List<Ticket> findByStatusAndBookedAtBefore(TicketStatus status, LocalDateTime cutoff);
}