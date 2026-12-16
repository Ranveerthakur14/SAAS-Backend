package com.example.businessflow.billing;


import com.example.businessflow.billing.dto.*;
import com.example.businessflow.common.PageResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminBillingController {

    private final BillingService billingService;

    @GetMapping("/plans")
    public PageResponse<PlanResponse> plans(@RequestParam(defaultValue = "0") int page,
                                            @RequestParam(defaultValue = "50") int size) {
        return billingService.listPlans(page, size);
    }

    @PostMapping("/plans")
    @ResponseStatus(HttpStatus.CREATED)
    public PlanResponse createPlan(@Valid @RequestBody PlanRequest request) {
        return billingService.createPlan(request);
    }

    @PutMapping("/plans/{id}")
    public PlanResponse updatePlan(@PathVariable Long id, @Valid @RequestBody PlanRequest request) {
        return billingService.updatePlan(id, request);
    }

    @GetMapping("/subscriptions")
    public PageResponse<SubscriptionResponse> subscriptions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) SubscriptionStatus status) {
        return billingService.listSubscriptions(page, size, search, status);
    }

    @PostMapping("/subscriptions")
    @ResponseStatus(HttpStatus.CREATED)
    public SubscriptionResponse createSubscription(@Valid @RequestBody SubscriptionRequest request) {
        return billingService.createSubscription(request);
    }

    @PutMapping("/subscriptions/{id}")
    public SubscriptionResponse updateSubscription(@PathVariable Long id,
                                                   @Valid @RequestBody SubscriptionRequest request) {
        return billingService.updateSubscription(id, request);
    }
}
