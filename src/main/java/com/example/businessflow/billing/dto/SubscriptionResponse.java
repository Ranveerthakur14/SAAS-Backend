package com.example.businessflow.billing.dto;




import java.time.LocalDate;

public record SubscriptionResponse(Long id,
                                   Long businessId,
                                   String businessName,
                                   Long planId,
                                   String planName,
                                   String status,
                                   LocalDate startDate,
                                   LocalDate endDate) {
}