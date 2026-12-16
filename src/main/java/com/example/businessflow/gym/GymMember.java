package com.example.businessflow.gym;


import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "gym_members")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class GymMember {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "business_id", nullable = false)
    private Long businessId;

    @Column(name = "full_name", nullable = false)
    private String fullName;

    @Column(nullable = false)
    private String phone;

    private String email;

    private String gender;

    @Column(name = "plan_id", nullable = false)
    private Long planId;

    @Column(name = "join_date", nullable = false)
    private LocalDate joinDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Column(nullable = false)
    private boolean active;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    /** ACTIVE / EXPIRED / INACTIVE, database mein store nahi hota, har baar nikalta hai. */
    public String currentStatus() {
        if (!active) {
            return "INACTIVE";
        }
        return endDate.isBefore(LocalDate.now()) ? "EXPIRED" : "ACTIVE";
    }
}
