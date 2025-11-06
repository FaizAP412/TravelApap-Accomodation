package apap.ti._5.accomodation_2306221352_be.restdto.response.accomodationbooking;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BookingChartResponseDTO {
    private Integer month;
    private Integer year;
    private List<PropertyRevenueDTO> propertyRevenues;
    private Long totalRevenue;
}

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
class PropertyRevenueDTO {
    private String propertyID;
    private String propertyName;
    private Long revenue;
}