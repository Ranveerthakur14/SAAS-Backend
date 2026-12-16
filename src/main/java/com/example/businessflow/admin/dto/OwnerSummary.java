package com.example.businessflow.admin.dto;




import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class OwnerSummary {
    private Long id;
    private String name;
    private String phone;
    private String email;
    private boolean active;
    private long businessCount;
    private LocalDateTime createdAt;
}