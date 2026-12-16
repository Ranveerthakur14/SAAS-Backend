package com.example.businessflow.billing;



import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "subscriptions")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Subscription {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "business_id", nullable = false)
    private Long businessId;

    @Column(name = "plan_id", nullable = false)
    private Long planId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SubscriptionStatus status;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    /** Date nikal gayi to ACTIVE/TRIAL bhi EXPIRED maana jayega. */
    public SubscriptionStatus effectiveStatus() {
        boolean live = status == SubscriptionStatus.ACTIVE || status == SubscriptionStatus.TRIAL;
        if (live && endDate.isBefore(LocalDate.now())) {
            return SubscriptionStatus.EXPIRED;
        }
        return status;
    }
}