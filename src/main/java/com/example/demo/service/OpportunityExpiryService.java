
package com.example.demo.service;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.entity.Opportunity;
import com.example.demo.entity.OpportunityStatus;
import com.example.demo.repository.OpportunityRepository;

@Service
public class OpportunityExpiryService {

    private static final ZoneId BUSINESS_ZONE =
            ZoneId.of("Asia/Kolkata");

    private final OpportunityRepository opportunityRepository;

    public OpportunityExpiryService(
            OpportunityRepository opportunityRepository) {

        this.opportunityRepository = opportunityRepository;
    }

    /**
     * Expires overdue OPEN opportunities.
     *
     * Rules:
     * 1. Past preferred date -> EXPIRED.
     * 2. Today's date with a time slot ->
     *    EXPIRED when the slot's ending time is reached.
     * 3. Today's date without a time slot ->
     *    remains OPEN until the next day.
     * 4. No preferred date -> remains OPEN.
     * 5. FILLED and CLOSED are never modified.
     */
    @Transactional
    public int expireOverdueOpenOpportunities() {

        LocalDateTime now =
                LocalDateTime.now(BUSINESS_ZONE);

        List<Opportunity> opportunities =
                opportunityRepository
                        .findByStatusAndPreferredDateIsNotNull(
                                OpportunityStatus.OPEN
                        );

        int expiredCount = 0;

        for (Opportunity opportunity : opportunities) {

            boolean expired = false;

            if (opportunity.getPreferredDate()
                    .isBefore(now.toLocalDate())) {

                expired = true;

            } else if (opportunity.getPreferredDate()
                    .isEqual(now.toLocalDate())
                    && opportunity.getPreferredTimeSlot() != null
                    && !opportunity.getPreferredTimeSlot().isBlank()) {

                try {

                    String[] times =
                            opportunity.getPreferredTimeSlot()
                                    .split("-", 2);

                    if (times.length != 2) {
                        continue;
                    }

                    LocalTime slotEnd =
                            LocalTime.parse(times[1]);

                    LocalDateTime expiryTime =
                            opportunity.getPreferredDate()
                                    .atTime(slotEnd);

                    if (!now.isBefore(expiryTime)) {
                        expired = true;
                    }

                } catch (DateTimeParseException exception) {

                    // Invalid legacy data should not be
                    // automatically expired without verification.
                    continue;
                }
            }

            if (expired) {

                opportunity.setStatus(
                        OpportunityStatus.EXPIRED
                );

                expiredCount++;
            }
        }

        if (expiredCount > 0) {
            opportunityRepository.saveAll(opportunities.stream()
                    .filter(o -> o.getStatus()
                            == OpportunityStatus.EXPIRED)
                    .toList());
        }

        return expiredCount;
    }

    /**
     * Runs automatically every 60 seconds.
     */
    @Scheduled(
            fixedDelayString =
                    "${app.opportunity.expiry.fixed-delay-ms:60000}"
    )
    public void scheduledExpiryCheck() {

        int expiredCount =
                expireOverdueOpenOpportunities();

        if (expiredCount > 0) {

            System.out.println(
                    "[OPPORTUNITY EXPIRY] Automatically expired "
                    + expiredCount
                    + " opportunity/opportunities."
            );
        }
    }
}
