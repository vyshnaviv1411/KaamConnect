package com.example.demo.service;
import com.example.demo.dto.BookingRescheduleRequest;
import com.example.demo.dto.BookingRescheduleDecisionRequest;
import org.springframework.data.domain.Page;
import com.example.demo.dto.WorkerBookingCancellationRequest;
import com.example.demo.dto.CustomerBookingCancellationRequest;
import com.example.demo.dto.CustomerBookingRequest;
import com.example.demo.dto.CustomerBookingResponse;
import com.example.demo.dto.CustomerInspectionFeeQuoteRequest;
import com.example.demo.dto.CustomerInspectionFeeQuoteResponse;
import com.example.demo.dto.WorkerBookingResponse;
import com.example.demo.dto.WorkerBookingRejectionRequest;
public interface BookingService {

    CustomerInspectionFeeQuoteResponse getCustomerInspectionFeeQuote(
            Long userId,
            CustomerInspectionFeeQuoteRequest request
    );

    CustomerBookingResponse createCustomerBooking(
            Long userId,
            CustomerBookingRequest request
    );

    Page<CustomerBookingResponse> getCustomerBookings(
            Long userId,
            int page,
            int size
    );

    CustomerBookingResponse getCustomerBookingById(
            Long userId,
            Long bookingId
    );

    CustomerBookingResponse cancelCustomerBooking(
            Long userId,
            Long bookingId,
            CustomerBookingCancellationRequest request
    );
    
    Page<WorkerBookingResponse> getWorkerBookingRequests(
            Long userId,
            int page,
            int size
    );

    WorkerBookingResponse getWorkerBookingById(
            Long userId,
            Long bookingId
    );

    WorkerBookingResponse acceptWorkerBooking(
            Long userId,
            Long bookingId
    );

    WorkerBookingResponse rejectWorkerBooking(
            Long userId,
            Long bookingId,
            WorkerBookingRejectionRequest request
    );
    
    WorkerBookingResponse cancelWorkerBooking(
            Long userId,
            Long bookingId,
            WorkerBookingCancellationRequest request
    );
    CustomerBookingResponse requestCustomerBookingReschedule(
            Long userId,
            Long bookingId,
            BookingRescheduleRequest request
    );

    WorkerBookingResponse requestWorkerBookingReschedule(
            Long userId,
            Long bookingId,
            BookingRescheduleRequest request
    );

    CustomerBookingResponse respondToWorkerReschedule(
            Long userId,
            Long bookingId,
            BookingRescheduleDecisionRequest request
    );

    WorkerBookingResponse respondToCustomerReschedule(
            Long userId,
            Long bookingId,
            BookingRescheduleDecisionRequest request
    );
}