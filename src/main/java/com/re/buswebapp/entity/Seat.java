package com.re.buswebapp.entity;

import com.re.buswebapp.enums.SeatStatus;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "seats",
        uniqueConstraints = @UniqueConstraint(
                name = "uq_seat_trip", columnNames = {"trip_id", "seat_number"}
        ),
        indexes = @Index(name = "idx_seat_status", columnList = "trip_id, status"))
public class Seat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "trip_id", nullable = false)
    private Trip trip;

    @Column(name = "seat_number", nullable = false, length = 10)
    private String seatNumber;

    @Column(nullable = false, columnDefinition = "TINYINT")
    private Integer floor = 1;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private SeatStatus status = SeatStatus.AVAILABLE;

    @Column(name = "held_until")
    private LocalDateTime heldUntil;

    @Version
    @Column(nullable = false)
    private Long version = 0L;

    public Seat() {}

    public Seat(Trip trip, String seatNumber, Integer floor) {
        this.trip = trip;
        this.seatNumber = seatNumber;
        this.floor = floor;
    }

    public Long getId() {
        return id;
    }

    public Trip getTrip() {
        return trip;
    }
    public void setTrip(Trip trip) {
        this.trip = trip;
    }

    public String getSeatNumber() {
        return seatNumber;
    }
    public void setSeatNumber(String seatNumber) {
        this.seatNumber = seatNumber;
    }

    public Integer getFloor() {
        return floor;
    }
    public void setFloor(Integer floor) {
        this.floor = floor;
    }

    public SeatStatus getStatus() {
        return status;
    }
    public void setStatus(SeatStatus status) {
        this.status = status;
    }

    public LocalDateTime getHeldUntil() {
        return heldUntil;
    }

    public void setHeldUntil(LocalDateTime heldUntil) {
        this.heldUntil = heldUntil;
    }

    public Long getVersion() { return version; }

    public boolean isHoldExpired() {
        return heldUntil != null && heldUntil.isBefore(LocalDateTime.now());
    }
}