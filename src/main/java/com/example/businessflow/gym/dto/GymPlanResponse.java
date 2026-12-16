package com.example.businessflow.gym.dto;




import java.math.BigDecimal;

public record GymPlanResponse(Long id,
                              String name,
                              int durationMonths,
                              BigDecimal price,
                              String description,
                              boolean active) {
}
