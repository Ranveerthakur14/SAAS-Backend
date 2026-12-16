package com.example.businessflow.auth.dto;



public record MeResponse(Long id, String name, String email, String role, BusinessInfo business) {
}