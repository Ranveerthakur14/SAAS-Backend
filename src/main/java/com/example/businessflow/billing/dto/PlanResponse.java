package com.example.businessflow.billing.dto;



import java.math.BigDecimal;

public record PlanResponse(Long id, String name, BigDecimal monthlyPrice, int memberLimit, boolean active) {
}
