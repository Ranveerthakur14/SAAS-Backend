package com.example.businessflow.gym;


import com.example.businessflow.business.Business;
import com.example.businessflow.business.CurrentBusinessService;
import com.example.businessflow.common.ApiException;
import com.example.businessflow.common.PageResponse;
import com.example.businessflow.gym.dto.GymPlanRequest;
import com.example.businessflow.gym.dto.GymPlanResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class GymPlanService {

    private static final String TYPE = "GYM";

    private final CurrentBusinessService currentBusiness;
    private final GymPlanRepository planRepository;
    private final GymMemberRepository memberRepository;

    public PageResponse<GymPlanResponse> list(Long userId, int page, int size, String search) {
        Business business = currentBusiness.require(userId, TYPE);
        String text = search == null ? "" : search.trim();
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100),
                Sort.by(Sort.Direction.DESC, "id"));

        Page<GymPlan> result = planRepository
                .findByBusinessIdAndNameContainingIgnoreCase(business.getId(), text, pageable);

        return new PageResponse<>(
                result.getContent().stream().map(this::toResponse).toList(),
                result.getTotalElements(), result.getTotalPages(),
                result.getNumber(), result.getSize());
    }

    @Transactional
    public GymPlanResponse create(Long userId, GymPlanRequest r) {
        Business business = currentBusiness.require(userId, TYPE);
        String name = r.getName().trim();

        if (planRepository.existsByBusinessIdAndNameIgnoreCase(business.getId(), name)) {
            throw fieldError("name", "Plan with this name already exists");
        }

        GymPlan saved = planRepository.save(GymPlan.builder()
                .businessId(business.getId())
                .name(name)
                .durationMonths(r.getDurationMonths())
                .price(r.getPrice())
                .description(blankToNull(r.getDescription()))
                .active(r.getActive() == null || r.getActive())
                .build());
        return toResponse(saved);
    }

    @Transactional
    public GymPlanResponse update(Long userId, Long id, GymPlanRequest r) {
        Business business = currentBusiness.require(userId, TYPE);

        GymPlan plan = planRepository.findByIdAndBusinessId(id, business.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Plan not found"));

        String name = r.getName().trim();
        if (planRepository.existsByBusinessIdAndNameIgnoreCaseAndIdNot(business.getId(), name, id)) {
            throw fieldError("name", "Plan with this name already exists");
        }

        plan.setName(name);
        plan.setDurationMonths(r.getDurationMonths());
        plan.setPrice(r.getPrice());
        plan.setDescription(blankToNull(r.getDescription()));
        if (r.getActive() != null) {
            plan.setActive(r.getActive());
        }
        return toResponse(planRepository.save(plan));
    }

    @Transactional
    public void delete(Long userId, Long id) {
        Business business = currentBusiness.require(userId, TYPE);

        GymPlan plan = planRepository.findByIdAndBusinessId(id, business.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Plan not found"));

        if (memberRepository.existsByBusinessIdAndPlanId(business.getId(), id)) {
            throw new ApiException(HttpStatus.CONFLICT,
                    "This plan has members. Deactivate it instead of deleting");
        }
        planRepository.delete(plan);
    }

    private GymPlanResponse toResponse(GymPlan p) {
        return new GymPlanResponse(p.getId(), p.getName(), p.getDurationMonths(),
                p.getPrice(), p.getDescription(), p.isActive());
    }

    private ApiException fieldError(String field, String message) {
        return new ApiException(HttpStatus.BAD_REQUEST,
                "Please correct the highlighted fields", Map.of(field, message));
    }

    private String blankToNull(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }
}