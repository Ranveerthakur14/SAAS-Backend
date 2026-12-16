package com.example.businessflow.billing;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Optional;

public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {

    Optional<Subscription> findByBusinessId(Long businessId);

    boolean existsByBusinessId(Long businessId);

    long countByStatusAndEndDateGreaterThanEqual(SubscriptionStatus status, LocalDate date);

    @Query(value = """
            select s from Subscription s, Business b
            where b.id = s.businessId
              and (:status is null or s.status = :status)
              and lower(b.name) like lower(concat('%', :search, '%'))
            order by s.id desc
            """,
            countQuery = """
            select count(s) from Subscription s, Business b
            where b.id = s.businessId
              and (:status is null or s.status = :status)
              and lower(b.name) like lower(concat('%', :search, '%'))
            """)
    Page<Subscription> search(@Param("status") SubscriptionStatus status,
                              @Param("search") String search,
                              Pageable pageable);
}