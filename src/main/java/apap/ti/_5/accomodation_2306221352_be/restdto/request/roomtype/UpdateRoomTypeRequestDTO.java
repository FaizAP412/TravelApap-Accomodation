package apap.ti._5.accomodation_2306221352_be.restdto.request.roomtype;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.UUID;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class UpdateRoomTypeRequestDTO {

    @NotNull(message = "Room type ID is required")
    private UUID roomTypeID;

    @NotNull(message = "Capacity is required")
    @Min(value = 1, message = "Capacity must be at least 1")
    @Max(value = 20, message = "Capacity cannot exceed 20")
    private int capacity;

    @NotNull(message = "Price is required")
    @Min(value = 1, message = "Price must be greater than 0")
    private long price;

    @NotBlank(message = "Room type description is required")
    @Size(min = 5, max = 500, message = "Description must be between 5 and 500 characters")
    private String description;

    @NotBlank(message = "Facility is required")
    @Size(min = 3, max = 300, message = "Facility must be between 3 and 300 characters")
    private String facility;
}