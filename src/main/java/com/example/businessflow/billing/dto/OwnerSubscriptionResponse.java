package com.example.businessflow.billing.dto;



import java.math.BigDecimal;
import java.time.LocalDate;

public record OwnerSubscriptionResponse(String planName,
                                        String status,
                                        LocalDate startDate,
                                        LocalDate endDate,
                                        BigDecimal monthlyPrice,
                                        Integer memberLimit) {
}
