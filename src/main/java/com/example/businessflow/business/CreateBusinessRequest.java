package com.example.businessflow.business;




import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateBusinessRequest {

    @NotBlank(message = "Business name required")
    private String businessName;

    @NotNull(message = "Category required (GYM, SALON or RESTAURANT)")
    private BusinessType category;
}