package com.example.businessflow.billing;


import com.example.businessflow.common.ApiException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FeatureGate {

    private final SubscriptionRepository subscriptionRepository;
    private final PlanRepository planRepository;

    /** Naya member jodne se pehle subscription aur plan ki limit check karta hai. */
    public void requireCanAddMember(Long businessId, long currentMembers) {
        Subscription sub = subscriptionRepository.findByBusinessId(businessId).orElse(null);
        if (sub == null) {
            return; // subscription nahi hai to abhi koi limit nahi (auto trial baad mein)
        }

        SubscriptionStatus status = sub.effectiveStatus();
        if (status == SubscriptionStatus.EXPIRED || status == SubscriptionStatus.CANCELLED) {
            throw new ApiException(HttpStatus.FORBIDDEN,
                    "Your subscription is " + status + ". Please renew to add members");
        }

        Plan plan = planRepository.findById(sub.getPlanId()).orElse(null);
        if (plan != null && currentMembers >= plan.getMemberLimit()) {
            throw new ApiException(HttpStatus.FORBIDDEN,
                    "Member limit reached for your plan (" + plan.getMemberLimit() + "). Please upgrade");
        }
    }
}