package apap.ti._5.accomodation_2306221352_be.restdto.request.roomtype;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class AddRoomTypeRequestDTO {

    @NotBlank(message = "Property ID is required")
    private String propertyID;

    @NotEmpty(message = "At least one room type is required")
    @Valid
    private List<CreateRoomTypeRequestDTO> roomTypes;
}