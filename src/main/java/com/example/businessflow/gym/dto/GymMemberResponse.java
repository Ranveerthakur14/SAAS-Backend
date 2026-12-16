package com.example.businessflow.gym.dto;


import java.time.LocalDate;

public record GymMemberResponse(Long id,
                                String fullName,
                                String phone,
                                String email,
                                String gender,
                                Long planId,
                                String planName,
                                LocalDate joinDate,
                                LocalDate endDate,
                                boolean active,
                                String status) {
}
