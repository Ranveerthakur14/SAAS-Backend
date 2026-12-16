package com.example.businessflow.admin;


import com.example.businessflow.admin.dto.AdminBusinessResponse;
import com.example.businessflow.admin.dto.StatsResponse;
import com.example.businessflow.admin.dto.StatusUpdateRequest;
import com.example.businessflow.business.BusinessStatus;
import com.example.businessflow.common.PageResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/stats")
    public StatsResponse stats() {
        return adminService.stats();
    }

    @GetMapping("/businesses")
    public PageResponse<AdminBusinessResponse> businesses(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) BusinessStatus status,
            @RequestParam(required = false) String type) {
        return adminService.listBusinesses(page, size, search, status, type);
    }

    @PatchMapping("/businesses/{id}/status")
    public AdminBusinessResponse updateStatus(@PathVariable Long id,
                                              @Valid @RequestBody StatusUpdateRequest request) {
        return adminService.updateStatus(id, request.getStatus());
    }
}
