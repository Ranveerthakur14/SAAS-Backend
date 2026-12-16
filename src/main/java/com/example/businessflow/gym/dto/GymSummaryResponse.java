package com.example.businessflow.gym.dto;





import java.util.List;

public record GymSummaryResponse(long totalMembers,
                                 long activeMembers,
                                 long expiredMembers,
                                 long activePlans,
                                 List<GymMemberResponse> expiringSoon) {
}