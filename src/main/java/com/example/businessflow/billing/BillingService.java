package com.example.businessflow.billing;


import com.example.businessflow.billing.dto.*;
import com.example.businessflow.business.Business;
import com.example.businessflow.business.BusinessRepository;
import com.example.businessflow.common.ApiException;
import com.example.businessflow.common.PageResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BillingService {

    private final PlanRepository planRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final BusinessRepository businessRepository;

    // ---------------- Plans ----------------

    public PageResponse<PlanResponse> listPlans(int page, int size) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100),
                Sort.by(Sort.Direction.DESC, "id"));
        Page<Plan> result = planRepository.findAll(pageable);

        return new PageResponse<>(
                result.getContent().stream().map(this::toPlanResponse).toList(),
                result.getTotalElements(), result.getTotalPages(),
                result.getNumber(), result.getSize());
    }

    @Transactional
    public PlanResponse createPlan(PlanRequest r) {
        String name = r.getName().trim();
        if (planRepository.existsByNameIgnoreCase(name)) {
            throw fieldError("name", "Plan with this name already exists");
        }

        Plan saved = planRepository.save(Plan.builder()
                .name(name)
                .monthlyPrice(r.getMonthlyPrice())
                .memberLimit(r.getMemberLimit())
                .active(r.getActive() == null || r.getActive())
                .build());
        return toPlanResponse(saved);
    }

    @Transactional
    public PlanResponse updatePlan(Long id, PlanRequest r) {
        Plan plan = planRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Plan not found"));

        String name = r.getName().trim();
        if (planRepository.existsByNameIgnoreCaseAndIdNot(name, id)) {
            throw fieldError("name", "Plan with this name already exists");
        }

        plan.setName(name);
        plan.setMonthlyPrice(r.getMonthlyPrice());
        plan.setMemberLimit(r.getMemberLimit());
        if (r.getActive() != null) {
            plan.setActive(r.getActive());
        }
        return toPlanResponse(planRepository.save(plan));
    }

    // ---------------- Subscriptions (admin) ----------------

    public PageResponse<SubscriptionResponse> listSubscriptions(int page, int size, String search,
                                                                SubscriptionStatus status) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100));
        String text = search == null ? "" : search.trim();

        Page<Subscription> result = subscriptionRepository.search(status, text, pageable);

        return new PageResponse<>(
                toSubscriptionResponses(result.getContent()),
                result.getTotalElements(), result.getTotalPages(),
                result.getNumber(), result.getSize());
    }

    @Transactional
    public SubscriptionResponse createSubscription(SubscriptionRequest r) {
        if (r.getBusinessId() == null) {
            throw fieldError("businessId", "Business required");
        }
        if (!businessRepository.existsById(r.getBusinessId())) {
            throw fieldError("businessId", "Business not found");
        }
        if (subscriptionRepository.existsByBusinessId(r.getBusinessId())) {
            throw fieldError("businessId", "This business already has a subscription. Edit it instead");
        }
        validateDates(r);
        checkPlanAssignable(r.getPlanId());

        Subscription saved = subscriptionRepository.save(Subscription.builder()
                .businessId(r.getBusinessId())
                .planId(r.getPlanId())
                .status(r.getStatus())
                .startDate(r.getStartDate())
                .endDate(r.getEndDate())
                .build());
        return toSubscriptionResponses(List.of(saved)).get(0);
    }

    @Transactional
    public SubscriptionResponse updateSubscription(Long id, SubscriptionRequest r) {
        Subscription s = subscriptionRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Subscription not found"));

        validateDates(r);
        if (!s.getPlanId().equals(r.getPlanId())) {
            checkPlanAssignable(r.getPlanId());
        }

        // businessId update mein badalta nahi
        s.setPlanId(r.getPlanId());
        s.setStatus(r.getStatus());
        s.setStartDate(r.getStartDate());
        s.setEndDate(r.getEndDate());
        subscriptionRepository.save(s);

        return toSubscriptionResponses(List.of(s)).get(0);
    }

    // ---------------- Owner ----------------

    public Optional<OwnerSubscriptionResponse> ownerSubscription(Long userId) {
        Business business = businessRepository.findByOwnerId(userId).orElse(null);
        if (business == null) {
            return Optional.empty();
        }

        return subscriptionRepository.findByBusinessId(business.getId()).map(s -> {
            Plan plan = planRepository.findById(s.getPlanId()).orElse(null);
            return new OwnerSubscriptionResponse(
                    plan != null ? plan.getName() : null,
                    s.effectiveStatus().name(),
                    s.getStartDate(),
                    s.getEndDate(),
                    plan != null ? plan.getMonthlyPrice() : null,
                    plan != null ? plan.getMemberLimit() : null);
        });
    }

    // ---------------- helpers ----------------

    private void validateDates(SubscriptionRequest r) {
        if (r.getEndDate().isBefore(r.getStartDate())) {
            throw fieldError("endDate", "End date must be on or after start date");
        }
    }

    private void checkPlanAssignable(Long planId) {
        Plan plan = planRepository.findById(planId)
                .orElseThrow(() -> fieldError("planId", "Plan not found"));
        if (!plan.isActive()) {
            throw fieldError("planId", "Plan is not active");
        }
    }

    private ApiException fieldError(String field, String message) {
        return new ApiException(HttpStatus.BAD_REQUEST,
                "Please correct the highlighted fields", Map.of(field, message));
    }

    private PlanResponse toPlanResponse(Plan p) {
        return new PlanResponse(p.getId(), p.getName(), p.getMonthlyPrice(), p.getMemberLimit(), p.isActive());
    }

    private List<SubscriptionResponse> toSubscriptionResponses(List<Subscription> subs) {
        List<Long> businessIds = subs.stream().map(Subscription::getBusinessId).distinct().toList();
        List<Long> planIds = subs.stream().map(Subscription::getPlanId).distinct().toList();

        Map<Long, Business> businesses = businessRepository.findAllById(businessIds).stream()
                .collect(Collectors.toMap(Business::getId, Function.identity()));
        Map<Long, Plan> plans = planRepository.findAllById(planIds).stream()
                .collect(Collectors.toMap(Plan::getId, Function.identity()));

        return subs.stream().map(s -> {
            Business b = businesses.get(s.getBusinessId());
            Plan p = plans.get(s.getPlanId());
            return new SubscriptionResponse(
                    s.getId(),
                    s.getBusinessId(),
                    b != null ? b.getName() : null,
                    s.getPlanId(),
                    p != null ? p.getName() : null,
                    s.effectiveStatus().name(),
                    s.getStartDate(),
                    s.getEndDate());
        }).toList();
    }
}
