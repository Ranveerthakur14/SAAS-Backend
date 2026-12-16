package com.example.businessflow.admin.dto;



import com.example.businessflow.business.BusinessStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class StatusUpdateRequest {

    @NotNull(message = "Status required (ACTIVE or SUSPENDED)")
    private BusinessStatus status;
}