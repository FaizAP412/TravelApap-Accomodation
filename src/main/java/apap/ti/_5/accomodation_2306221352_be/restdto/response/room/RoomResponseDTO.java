package apap.ti._5.accomodation_2306221352_be.restdto.response.room;

import java.time.LocalDateTime;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class RoomResponseDTO {
    private UUID roomID;
    private String roomNumber;
    private int status;
    private int availabilityStatus; // 1 = Available, 0 = Not Available (berdasarkan filter date)

    private LocalDateTime maintenanceStart;
    private LocalDateTime maintenanceEnd;
}