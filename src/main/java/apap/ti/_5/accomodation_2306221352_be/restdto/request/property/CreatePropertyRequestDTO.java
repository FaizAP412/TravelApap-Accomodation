package apap.ti._5.accomodation_2306221352_be.restdto.request.property;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

import apap.ti._5.accomodation_2306221352_be.restdto.request.roomtype.CreateRoomTypeRequestDTO;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class CreatePropertyRequestDTO {
    
    @NotBlank(message = "Property name is required")
    @Size(min = 3, max = 100, message = "Property name must be between 3 and 100 characters")
    private String propertyName;

    @NotNull(message = "Property type is required")
    @Min(value = 1, message = "Property type must be 1 (Hotel), 2 (Villa), or 3 (Apartment)")
    @Max(value = 3, message = "Property type must be 1 (Hotel), 2 (Villa), or 3 (Apartment)")
    private int type;

    @NotBlank(message = "Address is required")
    @Size(min = 5, max = 255, message = "Address must be between 5 and 255 characters")
    private String address;

    @NotNull(message = "Province is required")
    @Min(value = 1, message = "Invalid province")
    private int province;

    @NotBlank(message = "Description is required")
    @Size(min = 10, max = 1000, message = "Description must be between 10 and 1000 characters")
    private String description;

    @NotNull(message = "Owner name is required")
    @NotBlank(message = "Owner name cannot be empty")
    @Size(min = 3, max = 100, message = "Owner name must be between 3 and 100 characters")
    private String ownerName;

    @NotNull(message = "Owner ID is required")
    private UUID ownerID;

    @NotEmpty(message = "At least one room type is required")
    @Valid
    private List<CreateRoomTypeRequestDTO> roomTypes;
}