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
    PropertyResponseDTO getPropertyByID(UUID id);
    PropertyResponseDTO getPropertyDetailByID(UUID id, LocalDate checkInDate, LocalDate checkOutDate);
    PropertyResponseDTO createProperty(CreatePropertyRequestDTO property);
    PropertyResponseDTO updateProperty(UpdatePropertyRequestDTO property);
    boolean deletePropertyByID(UUID id);
    RoomTypeResponseDTO getRoomType(UUID id);
    List<RoomTypeResponseDTO> createNewRoomType(UUID propertyID, List<CreateRoomTypeRequestDTO> roomTypeRequest);
    RoomResponseDTO createRoomMaintenance(CreateRoomMaintenanceRequestDTO maintenanceRequest);
    
    // Test External API
    UserProfileDTO getUserProfile();
}
