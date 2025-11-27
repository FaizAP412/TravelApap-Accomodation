package apap.ti._5.accomodation_2306221352_be.restservice;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import apap.ti._5.accomodation_2306221352_be.restdto.response.property.PropertyResponseDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.response.room.RoomResponseDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.response.roomtype.RoomTypeResponseDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.external.UserProfileDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.request.property.*;
import apap.ti._5.accomodation_2306221352_be.restdto.request.room.CreateRoomMaintenanceRequestDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.request.roomtype.CreateRoomTypeRequestDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.request.roomtype.UpdateRoomTypeRequestDTO;

public interface PropertyRestService {
    long countAllProperties();
    List<PropertyResponseDTO> getAllProperties();
    List<PropertyResponseDTO> getAllPropertiesWithFilter(String name, Integer type, Integer status, String sortOrder);
    PropertyResponseDTO getPropertyByID(String id);
    PropertyResponseDTO getPropertyDetailByID(String id, LocalDate checkInDate, LocalDate checkOutDate);
    PropertyResponseDTO createProperty(CreatePropertyRequestDTO property);
    PropertyResponseDTO updateProperty(UpdatePropertyRequestDTO property);
    boolean deletePropertyByID(String id);
    RoomTypeResponseDTO getRoomType(String id);
    List<RoomTypeResponseDTO> createNewRoomType(String propertyID, List<CreateRoomTypeRequestDTO> roomTypeRequest);
    RoomResponseDTO createRoomMaintenance(CreateRoomMaintenanceRequestDTO maintenanceRequest);
    
    // Test External API
    UserProfileDTO getUserProfile();
}
