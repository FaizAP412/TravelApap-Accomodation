package apap.ti._5.accomodation_2306221352_be.restdto.response.roomtype;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

import apap.ti._5.accomodation_2306221352_be.restdto.response.room.RoomResponseDTO;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class RoomTypeResponseDTO {
    private UUID roomTypeID;
    private String name;
    private long price;
    private String description;
    private int capacity;
    private String facility;
    private int floor;
    private List<RoomResponseDTO> rooms;
}