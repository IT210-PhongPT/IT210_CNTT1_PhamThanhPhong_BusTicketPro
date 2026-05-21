package com.re.buswebapp.service;

import com.re.buswebapp.dto.response.TicketDetailResponse;
import com.re.buswebapp.entity.Seat;
import com.re.buswebapp.entity.Ticket;
import com.re.buswebapp.enums.SeatStatus;
import com.re.buswebapp.enums.TicketStatus;
import com.re.buswebapp.repository.SeatRepository;
import com.re.buswebapp.repository.TicketRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class StaffService {
    private final TicketRepository ticketRepository;
    private final SeatRepository seatRepository;

    public StaffService(TicketRepository ticketRepository,
                        SeatRepository seatRepository) {
        this.ticketRepository = ticketRepository;
        this.seatRepository   = seatRepository;
    }

    @Transactional(readOnly = true)
    public List<TicketDetailResponse> getPendingTickets() {
        return ticketRepository.findAllPendingWithDetails()
                .stream()
                .map(TicketDetailResponse::from)
                .collect(Collectors.toList());
    }

    @Transactional
    public void confirmTicket(Long ticketId) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy vé"));

        if (ticket.getStatus() != TicketStatus.PENDING) {
            throw new IllegalStateException("Vé không ở trạng thái chờ thanh toán");
        }

        ticket.setStatus(TicketStatus.PAID);
        ticket.setConfirmedAt(LocalDateTime.now());

        Seat seat = ticket.getSeat();
        seat.setStatus(SeatStatus.BOOKED);
        seat.setHeldUntil(null);

        seatRepository.save(seat);
        ticketRepository.save(ticket);
    }

    @Transactional
    public void cancelTicket(Long ticketId, String reason) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy vé"));

        if (ticket.getStatus() == TicketStatus.CANCELLED) {
            throw new IllegalStateException("Vé đã bị hủy trước đó");
        }

        ticket.setStatus(TicketStatus.CANCELLED);
        ticket.setCancelledAt(LocalDateTime.now());
        ticket.setCancelReason(reason != null ? reason : "Nhân viên hủy");
        Seat seat = ticket.getSeat();
        seat.setStatus(SeatStatus.AVAILABLE);
        seat.setHeldUntil(null);

        seatRepository.save(seat);
        ticketRepository.save(ticket);
    }
}