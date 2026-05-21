package com.re.buswebapp.dto.response;

import com.re.buswebapp.entity.Seat;
import com.re.buswebapp.enums.SeatStatus;

public class SeatResponse {
    private Long id;
    private String seatNumber;
    private Integer floor;
    private SeatStatus status;

    public static SeatResponse from(Seat seat) {
        SeatResponse dto = new SeatResponse();
        dto.id         = seat.getId();
        dto.seatNumber = seat.getSeatNumber();
        dto.floor      = seat.getFloor();
        // Ghế giữ tạm hết hạn coi như còn trống để hiển thị đúng CORE-05
        dto.status     = seat.isHoldExpired() ? SeatStatus.AVAILABLE : seat.getStatus();
        return dto;
    }

    public Long getId() {
        return id;
    }

    public String getSeatNumber() {
        return seatNumber;
    }

    public Integer getFloor() {
        return floor;
    }

    public SeatStatus getStatus() {
        return status;
    }
}