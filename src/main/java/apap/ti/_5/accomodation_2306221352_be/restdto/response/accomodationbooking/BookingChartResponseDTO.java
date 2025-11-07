package apap.ti._5.accomodation_2306221352_be.restdto.response.accomodationbooking;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import apap.ti._5.accomodation_2306221352_be.restdto.response.property.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BookingChartResponseDTO {
    private Integer month;
    private Integer year;
    private List<PropertyRevenueResponseDTO> propertyRevenues;
    private Long totalRevenue;
}