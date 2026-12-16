package com.example.businessflow.auth.dto;




import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class RegisterRequest {

    @NotBlank(message = "Owner name required")
    @Size(max = 100, message = "Name too long")
    private String ownerName;

    @NotBlank(message = "Phone required")
    @Pattern(regexp = "^[6-9]\\d{9}$", message = "Enter valid 10 digit phone number")
    private String phone;

    @NotBlank(message = "Business name required")
    @Size(max = 150, message = "Business name too long")
    private String businessName;

    @NotBlank(message = "Business type required")
    private String businessType;

    @NotBlank(message = "Email required")
    @Email(message = "Invalid email")
    private String email;

    @NotBlank(message = "Password required")
    @Size(min = 6, max = 72, message = "Password must be 6 to 72 characters")
    private String password;
}