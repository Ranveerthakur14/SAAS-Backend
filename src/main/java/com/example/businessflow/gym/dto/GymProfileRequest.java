package com.example.businessflow.gym.dto;



import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class GymProfileRequest {

    @NotBlank(message = "Gym name required")
    @Size(max = 150, message = "Name too long")
    private String name;

    @Pattern(regexp = "^$|^[6-9]\\d{9}$", message = "Enter valid 10 digit phone number")
    private String phone;

    @Size(max = 80, message = "City too long")
    private String city;

    @Size(max = 255, message = "Address too long")
    private String address;
}
