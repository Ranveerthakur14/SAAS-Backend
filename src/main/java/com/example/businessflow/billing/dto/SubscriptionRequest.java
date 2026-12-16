package com.example.businessflow.billing.dto;



import com.example.businessflow.billing.SubscriptionStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class SubscriptionRequest {

    private Long businessId;

    @NotNull(message = "Plan required")
    private Long planId;

    @NotNull(message = "Status required")
    private SubscriptionStatus status;

    @NotNull(message = "Start date required")
    private LocalDate startDate;

    @NotNull(message = "End date required")
    private LocalDate endDate;
}
