package com.example.businessflow.billing.dto;




import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class PlanRequest {

    @NotBlank(message = "Plan name required")
    @Size(max = 80, message = "Name too long")
    private String name;

    @NotNull(message = "Monthly price required")
    @DecimalMin(value = "0.0", message = "Price cannot be negative")
    private BigDecimal monthlyPrice;

    @NotNull(message = "Member limit required")
    @Min(value = 1, message = "Member limit must be at least 1")
    private Integer memberLimit;

    private Boolean active;
}