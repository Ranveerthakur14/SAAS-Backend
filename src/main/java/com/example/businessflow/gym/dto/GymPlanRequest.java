package com.example.businessflow.gym.dto;



import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class GymPlanRequest {

    @NotBlank(message = "Plan name required")
    @Size(max = 80, message = "Name too long")
    private String name;

    @NotNull(message = "Duration required")
    @Min(value = 1, message = "Duration must be at least 1 month")
    @Max(value = 60, message = "Duration cannot exceed 60 months")
    private Integer durationMonths;

    @NotNull(message = "Price required")
    @DecimalMin(value = "0.0", message = "Price cannot be negative")
    private BigDecimal price;

    @Size(max = 255, message = "Description too long")
    private String description;

    private Boolean active;
}
