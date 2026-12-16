package com.example.businessflow.admin.dto;




import java.time.LocalDateTime;

public record AdminBusinessResponse(Long id,
                                    String name,
                                    String type,
                                    String status,
                                    String ownerName,
                                    String ownerEmail,
                                    String phone,
                                    String city,
                                    LocalDateTime createdAt) {
}