package com.example.businessflow.gym;


import com.example.businessflow.billing.FeatureGate;
import com.example.businessflow.business.Business;
import com.example.businessflow.business.CurrentBusinessService;
import com.example.businessflow.common.ApiException;
import com.example.businessflow.common.PageResponse;
import com.example.businessflow.gym.dto.GymMemberRequest;
import com.example.businessflow.gym.dto.GymMemberResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GymMemberService {

    private static final String TYPE = "GYM";

    private final CurrentBusinessService currentBusiness;
    private final GymMemberRepository memberRepository;
    private final GymPlanRepository planRepository;
    private final FeatureGate featureGate;

    public PageResponse<GymMemberResponse> list(Long userId, int page, int size,
                                                String search, String status) {
        Business business = currentBusiness.require(userId, TYPE);
        String text = search == null ? "" : search.trim();
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100),
                Sort.by(Sort.Direction.DESC, "id"));

        Page<GymMember> result = memberRepository.search(
                business.getId(), text, normalizeStatus(status), LocalDate.now(), pageable);

        return new PageResponse<>(
                toResponses(result.getContent()),
                result.getTotalElements(), result.getTotalPages(),
                result.getNumber(), result.getSize());
    }

    @Transactional
    public GymMemberResponse create(Long userId, GymMemberRequest r) {
        Business business = currentBusiness.require(userId, TYPE);
        Long businessId = business.getId();

        if (memberRepository.existsByBusinessIdAndPhone(businessId, r.getPhone())) {
            throw fieldError("phone", "Member with this phone already exists");
        }
        GymPlan plan = findAssignablePlan(businessId, r.getPlanId());
        featureGate.requireCanAddMember(businessId, memberRepository.countByBusinessId(businessId));

        GymMember saved = memberRepository.save(GymMember.builder()
                .businessId(businessId)
                .fullName(r.getFullName().trim())
                .phone(r.getPhone())
                .email(blankToNull(r.getEmail()))
                .gender(blankToNull(r.getGender()))
                .planId(plan.getId())
                .joinDate(r.getJoinDate())
                .endDate(r.getJoinDate().plusMonths(plan.getDurationMonths()))
                .active(r.getActive() == null || r.getActive())
                .build());

        return toResponses(List.of(saved)).get(0);
    }

    @Transactional
    public GymMemberResponse update(Long userId, Long id, GymMemberRequest r) {
        Business business = currentBusiness.require(userId, TYPE);
        Long businessId = business.getId();

        GymMember member = memberRepository.findByIdAndBusinessId(id, businessId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Member not found"));

        if (memberRepository.existsByBusinessIdAndPhoneAndIdNot(businessId, r.getPhone(), id)) {
            throw fieldError("phone", "Member with this phone already exists");
        }

        GymPlan plan;
        if (member.getPlanId().equals(r.getPlanId())) {
            plan = planRepository.findByIdAndBusinessId(member.getPlanId(), businessId)
                    .orElseThrow(() -> fieldError("planId", "Plan not found"));
        } else {
            plan = findAssignablePlan(businessId, r.getPlanId());
        }

        member.setFullName(r.getFullName().trim());
        member.setPhone(r.getPhone());
        member.setEmail(blankToNull(r.getEmail()));
        member.setGender(blankToNull(r.getGender()));
        member.setPlanId(plan.getId());
        member.setJoinDate(r.getJoinDate());
        member.setEndDate(r.getJoinDate().plusMonths(plan.getDurationMonths()));
        if (r.getActive() != null) {
            member.setActive(r.getActive());
        }
        memberRepository.save(member);

        return toResponses(List.of(member)).get(0);
    }

    @Transactional
    public void delete(Long userId, Long id) {
        Business business = currentBusiness.require(userId, TYPE);

        GymMember member = memberRepository.findByIdAndBusinessId(id, business.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Member not found"));
        memberRepository.delete(member);
    }

    /** Summary service bhi isi ko use karti hai (expiringSoon ke liye). */
    public List<GymMemberResponse> toResponses(List<GymMember> members) {
        List<Long> planIds = members.stream().map(GymMember::getPlanId).distinct().toList();
        Map<Long, GymPlan> plans = planRepository.findAllById(planIds).stream()
                .collect(Collectors.toMap(GymPlan::getId, Function.identity()));

        return members.stream().map(m -> {
            GymPlan plan = plans.get(m.getPlanId());
            return new GymMemberResponse(
                    m.getId(), m.getFullName(), m.getPhone(), m.getEmail(), m.getGender(),
                    m.getPlanId(), plan != null ? plan.getName() : null,
                    m.getJoinDate(), m.getEndDate(), m.isActive(), m.currentStatus());
        }).toList();
    }

    private GymPlan findAssignablePlan(Long businessId, Long planId) {
        GymPlan plan = planRepository.findByIdAndBusinessId(planId, businessId)
                .orElseThrow(() -> fieldError("planId", "Plan not found"));
        if (!plan.isActive()) {
            throw fieldError("planId", "Plan is not active");
        }
        return plan;
    }

    private String normalizeStatus(String status) {
        if (status == null || status.isBlank()) {
            return "ALL";
        }
        String s = status.trim().toUpperCase();
        if (!s.equals("ALL") && !s.equals("ACTIVE") && !s.equals("EXPIRED") && !s.equals("INACTIVE")) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Invalid status. Use ACTIVE, EXPIRED or INACTIVE");
        }
        return s;
    }

    private ApiException fieldError(String field, String message) {
        return new ApiException(HttpStatus.BAD_REQUEST,
                "Please correct the highlighted fields", Map.of(field, message));
    }

    private String blankToNull(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }
}
