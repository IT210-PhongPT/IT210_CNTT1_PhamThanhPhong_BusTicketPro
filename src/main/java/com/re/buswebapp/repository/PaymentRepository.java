package com.re.buswebapp.repository;

import com.re.buswebapp.entity.Payment;
import com.re.buswebapp.enums.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    Optional<Payment> findByTicketId(Long ticketId);

    List<Payment> findByStatus(PaymentStatus status);
}