
package com.example.demo.service;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.entity.Booking;
import com.example.demo.entity.BookingStatus;
import com.example.demo.repository.BookingRepository;

@Service
public class BookingExpiryService {

    private static final ZoneId BUSINESS_ZONE =
            ZoneId.of("Asia/Kolkata");

    private final BookingRepository bookingRepository;

    public BookingExpiryService(
            BookingRepository bookingRepository) {

        this.bookingRepository = bookingRepository;
    }

    /**
     * Expires REQUESTED bookings whose appointment
     * start time has passed.
     *
     * ACCEPTED bookings and all other statuses
     * are deliberately left unchanged.
     */
    @Transactional
    public int expireOverdueRequestedBookings() {

        LocalDateTime now =
                LocalDateTime.now(BUSINESS_ZONE);

        List<Booking> overdueBookings =
                bookingRepository
                        .findByBookingStatusAndAppointmentStartDateTimeLessThanEqual(
                                BookingStatus.REQUESTED,
                                now
                        );

        if (overdueBookings.isEmpty()) {
            return 0;
        }

        for (Booking booking : overdueBookings) {

            booking.setBookingStatus(
                    BookingStatus.EXPIRED
            );
        }

        bookingRepository.saveAll(overdueBookings);

        return overdueBookings.size();
    }

    /**
     * Automatically checks for overdue requests
     * every 60 seconds by default.
     */
    @Scheduled(
    	    fixedDelayString =
    	        "${app.booking.expiry.fixed-delay-ms:60000}"
    	)
    	@Transactional
    	public void scheduledExpiryCheck() {

        int expiredCount =
                expireOverdueRequestedBookings();

        if (expiredCount > 0) {

            System.out.println(
                    "[BOOKING EXPIRY] Automatically expired "
                    + expiredCount
                    + " overdue booking request(s)."
            );
        }
    }
}

