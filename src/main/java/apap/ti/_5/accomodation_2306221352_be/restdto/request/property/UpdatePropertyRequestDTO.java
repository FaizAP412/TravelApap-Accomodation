package apap.ti._5.accomodation_2306221352_be.restdto.request.property;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

import apap.ti._5.accomodation_2306221352_be.restdto.request.roomtype.UpdateRoomTypeRequestDTO;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class UpdatePropertyRequestDTO {
    
    @NotBlank(message = "Property ID is required")
    private String propertyID;

    @NotBlank(message = "Property name is required")
    @Size(min = 3, max = 100, message = "Property name must be between 3 and 100 characters")
    private String propertyName;

    @NotBlank(message = "Address is required")
    @Size(min = 5, max = 255, message = "Address must be between 5 and 255 characters")
    private String address;

    @NotBlank(message = "Description is required")
    @Size(min = 10, max = 1000, message = "Description must be between 10 and 1000 characters")
    private String description;

    @NotEmpty(message = "At least one room type is required")
    @Valid
    private List<UpdateRoomTypeRequestDTO> roomTypes;
}