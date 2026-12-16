package com.example.businessflow.billing;



import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/owner")
@RequiredArgsConstructor
public class OwnerSubscriptionController {

    private final BillingService billingService;

    @GetMapping("/subscription")
    public ResponseEntity<Object> subscription(Authentication auth) {
        var result = billingService.ownerSubscription((Long) auth.getPrincipal());
        if (result.isPresent()) {
            return ResponseEntity.ok(result.get());
        }
        return ResponseEntity.ok(Map.of());   // subscription nahi hai to khaali object
    }
}