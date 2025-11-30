package apap.ti._5.accomodation_2306221352_be.restdto.external.rental;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RentalVendor {
    private String id;
    private String username;
    private String roleName;
    private String name;
    private String email;
    private Boolean gender;
    private String phone;
    private List<String> listOfLocations;
}