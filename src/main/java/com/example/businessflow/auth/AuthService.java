package com.example.businessflow.auth;

import com.example.businessflow.auth.dto.*;
import com.example.businessflow.billing.Plan;
import com.example.businessflow.billing.PlanRepository;
import com.example.businessflow.billing.Subscription;
import com.example.businessflow.billing.SubscriptionRepository;
import com.example.businessflow.billing.SubscriptionStatus;
import com.example.businessflow.business.Business;
import com.example.businessflow.business.BusinessRepository;
import com.example.businessflow.business.CategoryRepository;
import com.example.businessflow.common.ApiException;
import com.example.businessflow.user.Role;
import com.example.businessflow.user.User;
import com.example.businessflow.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.businessflow.common.LoginRateLimiter;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final LoginRateLimiter loginRateLimiter;
    private final UserRepository userRepository;
    private final BusinessRepository businessRepository;
    private final CategoryRepository categoryRepository;
    private final PlanRepository planRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Value("${app.trial-days:14}")
    private int trialDays;

    @Transactional
    public void register(RegisterRequest request) {
        String email = request.getEmail().trim().toLowerCase();
        String type = request.getBusinessType().trim().toUpperCase();

        Map<String, String> errors = new LinkedHashMap<>();
        if (userRepository.existsByEmail(email)) {
            errors.put("email", "Email already registered");
        }
        if (userRepository.existsByPhone(request.getPhone())) {
            errors.put("phone", "Phone already registered");
        }
        if (categoryRepository.findByCodeAndActiveTrue(type).isEmpty()) {
            errors.put("businessType", "Invalid business type");
        }
        if (!errors.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Please correct the highlighted fields", errors);
        }

        User user = userRepository.save(User.builder()
                .name(request.getOwnerName().trim())
                .phone(request.getPhone())
                .email(email)
                .password(passwordEncoder.encode(request.getPassword()))
                .role(Role.BUSINESS_OWNER)
                .build());

        Business business = businessRepository.save(Business.builder()
                .ownerId(user.getId())
                .name(request.getBusinessName().trim())
                .type(type)
                .phone(request.getPhone())
                .build());

        startTrial(business.getId());
    }

    public TokenResponse login(LoginRequest request, String ip) {
        String email = request.getEmail().trim().toLowerCase();
        String key = email + "|" + ip;

        loginRateLimiter.checkAllowed(key);

        User user = userRepository.findByEmail(email).orElse(null);
        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            loginRateLimiter.recordFailure(key);
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
        }

        loginRateLimiter.reset(key);
        return new TokenResponse(jwtService.generateToken(user.getId(), user.getRole()));
    }

    public MeResponse me(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid token"));

        BusinessInfo business = businessRepository.findByOwnerId(userId)
                .map(b -> new BusinessInfo(b.getId(), b.getName(), b.getType(), b.getStatus().name()))
                .orElse(null);

        return new MeResponse(user.getId(), user.getName(), user.getEmail(),
                user.getRole().name(), business);
    }

    /** "Trial" naam ka plan na mile to chup-chap skip, register fail nahi hoga. */
    private void startTrial(Long businessId) {
        Plan trialPlan = planRepository.findByNameIgnoreCase("Trial").orElse(null);
        if (trialPlan == null) {
            return;
        }
        LocalDate today = LocalDate.now();
        subscriptionRepository.save(Subscription.builder()
                .businessId(businessId)
                .planId(trialPlan.getId())
                .status(SubscriptionStatus.TRIAL)
                .startDate(today)
                .endDate(today.plusDays(trialDays))
                .build());
    }
}