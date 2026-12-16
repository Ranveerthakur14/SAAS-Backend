package com.example.businessflow.admin.dto;




import java.util.List;
import java.util.Map;

public record StatsResponse(long totalBusinesses,
                            long activeBusinesses,
                            long suspendedBusinesses,
                            long activeSubscriptions,
                            Map<String, Long> byType,
                            List<MonthCount> monthly,
                            List<AdminBusinessResponse> recent) {
}
