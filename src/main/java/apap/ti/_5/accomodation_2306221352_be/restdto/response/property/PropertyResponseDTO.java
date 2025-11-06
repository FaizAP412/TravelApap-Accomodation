package apap.ti._5.accomodation_2306221352_be.restdto.response.property;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import apap.ti._5.accomodation_2306221352_be.restdto.response.roomtype.RoomTypeResponseDTO;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class PropertyResponseDTO {
    private String propertyID;
    private String propertyName;
    private int type;
    private String address;
    private int province;
    private String description;
    private int totalRoom;
    private int activeStatus;
    private int income;
    private String ownerName;
    private UUID ownerID;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<RoomTypeResponseDTO> listRoomType;
}