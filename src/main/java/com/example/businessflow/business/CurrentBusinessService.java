package com.example.businessflow.business;



import com.example.businessflow.common.ApiException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CurrentBusinessService {

    private final BusinessRepository businessRepository;

    /** Logged-in owner ka business. Suspended ho to 403. */
    public Business require(Long userId) {
        Business business = businessRepository.findByOwnerId(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Business not found"));

        if (business.getStatus() == BusinessStatus.SUSPENDED) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Your business is suspended. Contact support");
        }
        return business;
    }

    /** Type bhi check karta hai, jaise sirf GYM wale business ke liye. */
    public Business require(Long userId, String expectedType) {
        Business business = require(userId);
        if (!business.getType().equalsIgnoreCase(expectedType)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "This feature is not available for your business type");
        }
        return business;
    }
}
