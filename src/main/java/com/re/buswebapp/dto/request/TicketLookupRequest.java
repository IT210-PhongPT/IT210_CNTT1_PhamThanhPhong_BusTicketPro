package com.re.buswebapp.dto.request;

import jakarta.validation.constraints.NotBlank;

public class TicketLookupRequest {
    @NotBlank(message = "Mã vé không được để trống")
    private String ticketCode;

    @NotBlank(message = "Số điện thoại không được để trống")
    private String phone;

    public String getTicketCode() {
        return ticketCode;
    }

    public void setTicketCode(String ticketCode) {
        this.ticketCode = ticketCode;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }
}