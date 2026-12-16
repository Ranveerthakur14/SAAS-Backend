package com.example.businessflow.gym;


import com.example.businessflow.common.PageResponse;
import com.example.businessflow.gym.dto.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/gym")
@RequiredArgsConstructor
public class GymController {

    private final GymService gymService;
    private final GymPlanService planService;
    private final GymMemberService memberService;


    private Long userId(Authentication auth) {
        return Long.valueOf(String.valueOf(auth.getPrincipal()));
    }

   // private Long userId(Authentication auth) {
     //   return (Long) auth.getPrincipal();
    //}

    // ---------- summary ----------

    @GetMapping("/summary")
    public GymSummaryResponse summary(Authentication auth) {
        return gymService.summary(userId(auth));
    }

    // ---------- plans ----------

    @GetMapping("/plans")
    public PageResponse<GymPlanResponse> plans(Authentication auth,
                                               @RequestParam(defaultValue = "0") int page,
                                               @RequestParam(defaultValue = "50") int size,
                                               @RequestParam(required = false) String search) {
        return planService.list(userId(auth), page, size, search);
    }

    @PostMapping("/plans")
    @ResponseStatus(HttpStatus.CREATED)
    public GymPlanResponse createPlan(Authentication auth, @Valid @RequestBody GymPlanRequest request) {
        return planService.create(userId(auth), request);
    }

    @PutMapping("/plans/{id}")
    public GymPlanResponse updatePlan(Authentication auth, @PathVariable Long id,
                                      @Valid @RequestBody GymPlanRequest request) {
        return planService.update(userId(auth), id, request);
    }

    @DeleteMapping("/plans/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletePlan(Authentication auth, @PathVariable Long id) {
        planService.delete(userId(auth), id);
    }

    // ---------- members ----------

    @GetMapping("/members")
    public PageResponse<GymMemberResponse> members(Authentication auth,
                                                   @RequestParam(defaultValue = "0") int page,
                                                   @RequestParam(defaultValue = "10") int size,
                                                   @RequestParam(required = false) String search,
                                                   @RequestParam(required = false) String status) {
        return memberService.list(userId(auth), page, size, search, status);
    }

    @PostMapping("/members")
    @ResponseStatus(HttpStatus.CREATED)
    public GymMemberResponse createMember(Authentication auth,
                                          @Valid @RequestBody GymMemberRequest request) {
        return memberService.create(userId(auth), request);
    }

    @PutMapping("/members/{id}")
    public GymMemberResponse updateMember(Authentication auth, @PathVariable Long id,
                                          @Valid @RequestBody GymMemberRequest request) {
        return memberService.update(userId(auth), id, request);
    }

    @DeleteMapping("/members/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteMember(Authentication auth, @PathVariable Long id) {
        memberService.delete(userId(auth), id);
    }

    // ---------- profile ----------

    @GetMapping("/profile")
    public GymProfileResponse profile(Authentication auth) {
        return gymService.profile(userId(auth));
    }

    @PutMapping("/profile")
    public GymProfileResponse updateProfile(Authentication auth,
                                            @Valid @RequestBody GymProfileRequest request) {
        return gymService.updateProfile(userId(auth), request);
    }
}
