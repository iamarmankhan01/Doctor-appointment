package com.booking_service.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.booking_service.entity.BookingConfirmation;

public interface BookingConfirmationRepository extends JpaRepository<BookingConfirmation, Long> {
}