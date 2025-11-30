package apap.ti._5.accomodation_2306221352_be.restdto.external;

import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO untuk menerima response dari Insurance-App GET /api/policies/{id}
 * Struktur ini menyesuaikan dengan PolicyDTO dari insurance-app
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InsurancePolicyDTO {
    
    // Policy fields wrapped in policy object
    private PolicyData policy;
    private String displayId;
    private String displayUserId;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PolicyData {
        private String id;
        private String bookingId;
        private String userId;
        private LocalDate startDate;
        private String service; // ACCOMMODATION, FLIGHT, VEHICLE_RENTAL, TOUR_PACKAGE
        private Integer totalPrice;
        private Integer totalCoverage;
        private String status; // CREATED, PAID, EXPIRED, PARTIALLY_CLAIMED, FULLY_CLAIMED
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
        private List<OrderedPlanDTO> orderedPlans;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OrderedPlanDTO {
        private String id;
        private String status;
        private LocalDate expiredDate;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
        private InsurancePlanDTO insurancePlan;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class InsurancePlanDTO {
        private String id;
        private String planName;
        private Integer price;
        private Integer coverage;
        private Integer expiredByDays;
        private List<String> applicableService;
    }

    // ===== HELPER METHODS untuk Support Ticket =====
    
    /**
     * Get policy ID for support ticket
     */
    public String getPolicyId() {
        return policy != null ? policy.getId() : null;
    }

    /**
     * Get status as String
     */
    public String getStatus() {
        return policy != null ? policy.getStatus() : null;
    }

    /**
     * Get service type
     */
    public String getService() {
        return policy != null ? policy.getService() : null;
    }

    /**
     * Get total price
     */
    public Integer getTotalPrice() {
        return policy != null ? policy.getTotalPrice() : null;
    }

    /**
     * Get total coverage
     */
    public Integer getTotalCoverage() {
        return policy != null ? policy.getTotalCoverage() : null;
    }

    /**
     * Get list of plan names
     */
    public String getPlanNames() {
        if (policy == null || policy.getOrderedPlans() == null) {
            return null;
        }
        return policy.getOrderedPlans().stream()
            .filter(op -> op.getInsurancePlan() != null)
            .map(op -> op.getInsurancePlan().getPlanName())
            .reduce((a, b) -> a + ", " + b)
            .orElse(null);
    }
}
