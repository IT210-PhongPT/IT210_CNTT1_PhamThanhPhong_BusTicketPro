package com.re.buswebapp.service;

import com.re.buswebapp.dto.request.BookingRequest;
import com.re.buswebapp.dto.response.TicketDetailResponse;
import com.re.buswebapp.entity.Seat;
import com.re.buswebapp.entity.Ticket;
import com.re.buswebapp.entity.Trip;
import com.re.buswebapp.entity.User;
import com.re.buswebapp.enums.SeatStatus;
import com.re.buswebapp.enums.TicketStatus;
import com.re.buswebapp.repository.SeatRepository;
import com.re.buswebapp.repository.TicketRepository;
import com.re.buswebapp.repository.TripRepository;
import com.re.buswebapp.repository.UserRepository;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class BookingService {
    private final TicketRepository ticketRepository;
    private final SeatRepository seatRepository;
    private final TripRepository tripRepository;
    private final UserRepository userRepository;

    public BookingService(TicketRepository ticketRepository,
                          SeatRepository seatRepository,
                          TripRepository tripRepository,
                          UserRepository userRepository) {
        this.ticketRepository = ticketRepository;
        this.seatRepository   = seatRepository;
        this.tripRepository   = tripRepository;
        this.userRepository   = userRepository;
    }

    @Transactional
    public TicketDetailResponse book(BookingRequest request, String username) {
        Seat seat = seatRepository.findByIdWithLock(request.getSeatId())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy ghế"));

        if (seat.getStatus() == SeatStatus.PENDING && !seat.isHoldExpired()) {
            throw new IllegalStateException("Ghế đang được giữ bởi người khác, vui lòng chọn ghế khác");
        }
        if (seat.getStatus() == SeatStatus.BOOKED) {
            throw new IllegalStateException("Ghế đã được đặt, vui lòng chọn ghế khác");
        }

        Trip trip = tripRepository.findByIdWithDetails(request.getTripId())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy chuyến xe"));

        Ticket ticket = new Ticket();
        ticket.setTicketCode(generateTicketCode());
        ticket.setTrip(trip);
        ticket.setSeat(seat);
        ticket.setPassengerName(request.getPassengerName());
        ticket.setPassengerPhone(request.getPassengerPhone());
        ticket.setPassengerEmail(request.getPassengerEmail());
        ticket.setTotalPrice(trip.getBasePrice());
        ticket.setStatus(TicketStatus.PENDING);

        if (username != null) {
            userRepository.findByUsername(username).ifPresent(ticket::setUser);
        }

        seat.setStatus(SeatStatus.PENDING);
        seat.setHeldUntil(LocalDateTime.now().plusMinutes(15));

        try {
            seatRepository.save(seat);
            ticketRepository.save(ticket);
        } catch (OptimisticLockingFailureException e) {
            throw new IllegalStateException("Ghế vừa được đặt bởi người khác, vui lòng thử lại");
        }

        return TicketDetailResponse.from(
                ticketRepository.findByTicketCodeWithDetails(ticket.getTicketCode())
                        .orElseThrow()
        );
    }

    @Transactional(readOnly = true)
    public TicketDetailResponse lookup(String ticketCode, String phone) {
        Ticket ticket = ticketRepository.findByTicketCodeAndPhone(ticketCode, phone)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy vé với mã và số điện thoại đã nhập"));
        return TicketDetailResponse.from(ticket);
    }

    @Transactional
    public void cancelByPassenger(String ticketCode, String username) {
        Ticket ticket = ticketRepository.findByTicketCodeWithDetails(ticketCode)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy vé"));
        if (ticket.getUser() == null || !ticket.getUser().getUsername().equals(username)) {
            throw new IllegalStateException("Bạn không có quyền hủy vé này");
        }

        if (ticket.getStatus() == TicketStatus.CANCELLED) {
            throw new IllegalStateException("Vé đã bị hủy trước đó");
        }

        LocalDateTime deadline = ticket.getTrip().getDepartureTime().minusHours(12);
        if (LocalDateTime.now().isAfter(deadline)) {
            throw new IllegalStateException("Chỉ được hủy vé trước 12 tiếng so với giờ khởi hành");
        }

        ticket.setStatus(TicketStatus.CANCELLED);
        ticket.setCancelledAt(LocalDateTime.now());
        ticket.setCancelReason("Hành khách chủ động hủy");

        Seat seat = ticket.getSeat();
        seat.setStatus(SeatStatus.AVAILABLE);
        seat.setHeldUntil(null);

        seatRepository.save(seat);
        ticketRepository.save(ticket);
    }

    @Transactional(readOnly = true)
    public List<TicketDetailResponse> getMyTickets(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy người dùng"));
        return ticketRepository.findByUserIdWithDetails(user.getId())
                .stream()
                .map(TicketDetailResponse::from)
                .collect(Collectors.toList());
    }

    private String generateTicketCode() {
        return "BTP-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}