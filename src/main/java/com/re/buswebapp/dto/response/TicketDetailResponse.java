package com.re.buswebapp.dto.response;

import com.re.buswebapp.entity.Ticket;
import com.re.buswebapp.enums.TicketStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class TicketDetailResponse {
    private Long id;
    private String ticketCode;
    private TicketStatus status;
    private BigDecimal totalPrice;
    private LocalDateTime bookedAt;

    private String passengerName;
    private String passengerPhone;
    private String passengerEmail;

    private String originName;
    private String destinationName;
    private LocalDateTime departureTime;
    private LocalDateTime arrivalTime;

    private String licensePlate;
    private String busType;
    private String driverName;
    private String driverPhone;

    private String seatNumber;
    private Integer floor;

    public static TicketDetailResponse from(Ticket ticket) {
        TicketDetailResponse dto = new TicketDetailResponse();
        dto.id              = ticket.getId();
        dto.ticketCode      = ticket.getTicketCode();
        dto.status          = ticket.getStatus();
        dto.totalPrice      = ticket.getTotalPrice();
        dto.bookedAt        = ticket.getBookedAt();
        dto.passengerName   = ticket.getPassengerName();
        dto.passengerPhone  = ticket.getPassengerPhone();
        dto.passengerEmail  = ticket.getPassengerEmail();
        dto.originName      = ticket.getTrip().getRoute().getOrigin().getName();
        dto.destinationName = ticket.getTrip().getRoute().getDestination().getName();
        dto.departureTime   = ticket.getTrip().getDepartureTime();
        dto.arrivalTime     = ticket.getTrip().getArrivalTime();
        dto.licensePlate    = ticket.getTrip().getBus().getLicensePlate();
        dto.busType         = ticket.getTrip().getBus().getBusType();
        dto.driverName      = ticket.getTrip().getBus().getDriverName();
        dto.driverPhone     = ticket.getTrip().getBus().getDriverPhone();
        dto.seatNumber      = ticket.getSeat().getSeatNumber();
        dto.floor           = ticket.getSeat().getFloor();
        return dto;
    }

    public Long getId() {
        return id;
    }

    public String getTicketCode() {
        return ticketCode;
    }

    public TicketStatus getStatus() {
        return status;
    }

    public BigDecimal getTotalPrice() {
        return totalPrice;
    }

    public LocalDateTime getBookedAt() {
        return bookedAt;
    }

    public String getPassengerName() {
        return passengerName;
    }

    public String getPassengerPhone() {
        return passengerPhone;
    }

    public String getPassengerEmail() {
        return passengerEmail;
    }

    public String getOriginName() {
        return originName;
    }

    public String getDestinationName() {
        return destinationName;
    }

    public LocalDateTime getDepartureTime() {
        return departureTime;
    }

    public LocalDateTime getArrivalTime() {
        return arrivalTime;
    }

    public String getLicensePlate() {
        return licensePlate;
    }

    public String getBusType() {
        return busType;
    }

    public String getDriverName() {
        return driverName;
    }

    public String getDriverPhone() {
        return driverPhone;
    }

    public String getSeatNumber() {
        return seatNumber;
    }

    public Integer getFloor() {
        return floor;
    }
}