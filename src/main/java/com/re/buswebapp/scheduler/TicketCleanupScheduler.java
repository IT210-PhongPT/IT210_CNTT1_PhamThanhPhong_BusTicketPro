package com.re.buswebapp.scheduler;

import com.re.buswebapp.entity.Seat;
import com.re.buswebapp.entity.Ticket;
import com.re.buswebapp.enums.SeatStatus;
import com.re.buswebapp.enums.TicketStatus;
import com.re.buswebapp.repository.SeatRepository;
import com.re.buswebapp.repository.TicketRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class TicketCleanupScheduler {

    private final TicketRepository ticketRepository;
    private final SeatRepository seatRepository;

    public TicketCleanupScheduler(TicketRepository ticketRepository,
                                  SeatRepository seatRepository) {
        this.ticketRepository = ticketRepository;
        this.seatRepository = seatRepository;
    }

    @Scheduled(fixedRate = 600_000)
    @Transactional
    public void cancelExpiredPendingTickets() {
        LocalDateTime cutoff = LocalDateTime.now().minusMinutes(30);

        List<Ticket> expiredTickets = ticketRepository.findByStatus(TicketStatus.PENDING)
                .stream()
                .filter(t -> t.getBookedAt().isBefore(cutoff))
                .toList();

        for (Ticket ticket : expiredTickets) {
            ticket.setStatus(TicketStatus.CANCELLED);
            ticket.setCancelledAt(LocalDateTime.now());
            ticket.setCancelReason("Tự động hủy: quá 30 phút chưa thanh toán");
            ticketRepository.save(ticket);

            Seat seat = ticket.getSeat();
            seat.setStatus(SeatStatus.AVAILABLE);
            seat.setHeldUntil(null);
            seatRepository.save(seat);
        }

        if (!expiredTickets.isEmpty()) {
            System.out.printf("[Scheduler %s] Đã hủy %d vé PENDING quá hạn%n",
                    LocalDateTime.now(), expiredTickets.size());
        }
    }
}