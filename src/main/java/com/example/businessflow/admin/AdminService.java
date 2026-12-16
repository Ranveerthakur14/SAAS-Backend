package com.example.businessflow.admin;


import com.example.businessflow.billing.SubscriptionRepository;
import com.example.businessflow.billing.SubscriptionStatus;
import com.example.businessflow.admin.dto.AdminBusinessResponse;
import com.example.businessflow.admin.dto.MonthCount;
import com.example.businessflow.admin.dto.StatsResponse;
import com.example.businessflow.business.Business;
import com.example.businessflow.business.BusinessRepository;
import com.example.businessflow.business.BusinessStatus;
import com.example.businessflow.business.CategoryRepository;
import com.example.businessflow.common.ApiException;
import com.example.businessflow.common.PageResponse;
import com.example.businessflow.user.User;
import com.example.businessflow.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final BusinessRepository businessRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final SubscriptionRepository subscriptionRepository;

    public StatsResponse stats() {
        long total = businessRepository.count();
        long active = businessRepository.countByStatus(BusinessStatus.ACTIVE);
        long suspended = businessRepository.countByStatus(BusinessStatus.SUSPENDED);

        // Har category dikhe, 0 ke saath bhi
        Map<String, Long> byType = new LinkedHashMap<>();
        categoryRepository.findByActiveTrue().forEach(c -> byType.put(c.getCode(), 0L));
        for (Object[] row : businessRepository.countGroupedByType()) {
            byType.put((String) row[0], (Long) row[1]);
        }

        // Pichhle 6 mahine ki registrations
        List<MonthCount> monthly = new ArrayList<>();
        LocalDate today = LocalDate.now();
        for (int i = 5; i >= 0; i--) {
            LocalDate month = today.minusMonths(i);
            LocalDateTime from = month.withDayOfMonth(1).atStartOfDay();
            LocalDateTime to = from.plusMonths(1);
            long count = businessRepository
                    .countByCreatedAtGreaterThanEqualAndCreatedAtLessThan(from, to);
            monthly.add(new MonthCount(
                    month.getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH), count));
        }

        List<AdminBusinessResponse> recent = toResponses(businessRepository.findTop5ByOrderByIdDesc());

        // activeSubscriptions Phase C mein subscriptions table ke baad jodenge
       // return new StatsResponse(total, active, suspended, 0L, byType, monthly, recent);
        long activeSubscriptions = subscriptionRepository
                .countByStatusAndEndDateGreaterThanEqual(SubscriptionStatus.ACTIVE, LocalDate.now());

        return new StatsResponse(total, active, suspended, activeSubscriptions, byType, monthly, recent);
    }

    public PageResponse<AdminBusinessResponse> listBusinesses(int page, int size, String search,
                                                              BusinessStatus status, String type) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100));
        String searchText = search == null ? "" : search.trim();
        String typeCode = (type == null || type.isBlank()) ? null : type.trim().toUpperCase();

        Page<Business> result = businessRepository.search(status, typeCode, searchText, pageable);

        return new PageResponse<>(
                toResponses(result.getContent()),
                result.getTotalElements(),
                result.getTotalPages(),
                result.getNumber(),
                result.getSize());
    }

    @Transactional
    public AdminBusinessResponse updateStatus(Long businessId, BusinessStatus status) {
        Business business = businessRepository.findById(businessId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Business not found"));

        business.setStatus(status);
        businessRepository.save(business);
        return toResponses(List.of(business)).get(0);
    }

    private List<AdminBusinessResponse> toResponses(List<Business> businesses) {
        List<Long> ownerIds = businesses.stream().map(Business::getOwnerId).distinct().toList();
        Map<Long, User> owners = userRepository.findAllById(ownerIds).stream()
                .collect(Collectors.toMap(User::getId, Function.identity()));

        return businesses.stream().map(b -> {
            User owner = owners.get(b.getOwnerId());
            return new AdminBusinessResponse(
                    b.getId(),
                    b.getName(),
                    b.getType(),
                    b.getStatus().name(),
                    owner != null ? owner.getName() : null,
                    owner != null ? owner.getEmail() : null,
                    b.getPhone(),
                    b.getCity(),
                    b.getCreatedAt());
        }).toList();
    }
}