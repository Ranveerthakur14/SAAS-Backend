package com.example.businessflow.gym;



import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface GymMemberRepository extends JpaRepository<GymMember, Long> {

    Optional<GymMember> findByIdAndBusinessId(Long id, Long businessId);

    boolean existsByBusinessIdAndPhone(Long businessId, String phone);

    boolean existsByBusinessIdAndPhoneAndIdNot(Long businessId, String phone, Long id);

    boolean existsByBusinessIdAndPlanId(Long businessId, Long planId);

    long countByBusinessId(Long businessId);

    long countByBusinessIdAndActiveTrueAndEndDateGreaterThanEqual(Long businessId, LocalDate date);

    long countByBusinessIdAndActiveTrueAndEndDateLessThan(Long businessId, LocalDate date);

    List<GymMember> findByBusinessIdAndActiveTrueAndEndDateBetweenOrderByEndDateAsc(
            Long businessId, LocalDate from, LocalDate to);

    @Query("""
            select m from GymMember m
            where m.businessId = :businessId
              and (lower(m.fullName) like lower(concat('%', :search, '%'))
                   or m.phone like concat('%', :search, '%'))
              and (:status = 'ALL'
                   or (:status = 'ACTIVE' and m.active = true and m.endDate >= :today)
                   or (:status = 'EXPIRED' and m.active = true and m.endDate < :today)
                   or (:status = 'INACTIVE' and m.active = false))
            """)
    Page<GymMember> search(@Param("businessId") Long businessId,
                           @Param("search") String search,
                           @Param("status") String status,
                           @Param("today") LocalDate today,
                           Pageable pageable);
}