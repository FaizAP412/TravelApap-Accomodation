package apap.ti._5.accomodation_2306221352_be.restdto.request.room;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateRoomMaintenanceRequestDTO {
    
    @NotNull(message = "Room ID is required")
    private UUID roomID;
    
    @NotNull(message = "Maintenance start date is required")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime maintenanceStart;
    
    @NotNull(message = "Maintenance end date is required")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime maintenanceEnd;
}