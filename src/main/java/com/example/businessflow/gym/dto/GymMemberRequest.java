package com.example.businessflow.gym.dto;



import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDate;

@Data
public class GymMemberRequest {

    @NotBlank(message = "Full name required")
    @Size(max = 100, message = "Name too long")
    private String fullName;

    @NotBlank(message = "Phone required")
    @Pattern(regexp = "^[6-9]\\d{9}$", message = "Enter valid 10 digit phone number")
    private String phone;

    @Email(message = "Invalid email")
    @Size(max = 150, message = "Email too long")
    private String email;

    @Size(max = 10, message = "Invalid gender")
    private String gender;

    @NotNull(message = "Plan required")
    private Long planId;

    @NotNull(message = "Join date required")
    private LocalDate joinDate;

    private Boolean active;
}
