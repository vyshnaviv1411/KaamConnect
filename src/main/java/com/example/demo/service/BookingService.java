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
import com.example.demo.dto.ContactSharingConsentRequest;
import com.example.demo.dto.OpportunityBookingRequest;
import com.example.demo.dto.WorkerDailySlotsResponse;
import java.time.LocalDate;
public interface BookingService {

    CustomerInspectionFeeQuoteResponse getOpportunityInspectionFeeQuote(
            Long userId,
            Long opportunityId);

    WorkerDailySlotsResponse getOpportunityDailySlots(
            Long userId,
            Long opportunityId,
            LocalDate date);

    CustomerBookingResponse createOpportunityInspectionBooking(
            Long userId,
            Long opportunityId,
            OpportunityBookingRequest request);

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

    CustomerBookingResponse updateCustomerContactSharingConsent(
            Long userId,
            Long bookingId,
            ContactSharingConsentRequest request);
    
    Page<WorkerBookingResponse> getWorkerBookingRequests(
            Long userId,
            int page,
            int size
    );

    Page<WorkerBookingResponse> getWorkerBookings(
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

    WorkerBookingResponse updateWorkerContactSharingConsent(
            Long userId,
            Long bookingId,
            ContactSharingConsentRequest request);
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