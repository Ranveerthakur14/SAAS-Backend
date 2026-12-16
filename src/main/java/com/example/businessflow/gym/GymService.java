package com.example.businessflow.gym;


import com.example.businessflow.business.Business;
import com.example.businessflow.business.BusinessRepository;
import com.example.businessflow.business.CurrentBusinessService;
import com.example.businessflow.gym.dto.GymProfileRequest;
import com.example.businessflow.gym.dto.GymProfileResponse;
import com.example.businessflow.gym.dto.GymSummaryResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class GymService {

    private static final String TYPE = "GYM";

    private final CurrentBusinessService currentBusiness;
    private final BusinessRepository businessRepository;
    private final GymMemberRepository memberRepository;
    private final GymPlanRepository planRepository;
    private final GymMemberService memberService;

    public GymSummaryResponse summary(Long userId) {
        Business business = currentBusiness.require(userId, TYPE);
        Long id = business.getId();
        LocalDate today = LocalDate.now();

        long total = memberRepository.countByBusinessId(id);
        long active = memberRepository
                .countByBusinessIdAndActiveTrueAndEndDateGreaterThanEqual(id, today);
        long expired = memberRepository
                .countByBusinessIdAndActiveTrueAndEndDateLessThan(id, today);
        long activePlans = planRepository.countByBusinessIdAndActiveTrue(id);

        var expiringSoon = memberService.toResponses(
                memberRepository.findByBusinessIdAndActiveTrueAndEndDateBetweenOrderByEndDateAsc(
                        id, today, today.plusDays(7)));

        return new GymSummaryResponse(total, active, expired, activePlans, expiringSoon);
    }

    public GymProfileResponse profile(Long userId) {
        Business business = currentBusiness.require(userId, TYPE);
        return toProfile(business);
    }

    @Transactional
    public GymProfileResponse updateProfile(Long userId, GymProfileRequest r) {
        Business business = currentBusiness.require(userId, TYPE);

        business.setName(r.getName().trim());
        business.setPhone(blankToNull(r.getPhone()));
        business.setCity(blankToNull(r.getCity()));
        business.setAddress(blankToNull(r.getAddress()));

        return toProfile(businessRepository.save(business));
    }

    private GymProfileResponse toProfile(Business b) {
        return new GymProfileResponse(b.getName(), b.getPhone(), b.getCity(), b.getAddress());
    }

    private String blankToNull(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }
}
