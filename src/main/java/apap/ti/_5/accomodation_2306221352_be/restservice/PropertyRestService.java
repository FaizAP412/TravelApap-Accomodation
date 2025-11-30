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

/**
 * Service interface for managing property-related operations.
 * <p>
 * Provides methods for CRUD operations on properties, room types,
 * and room maintenance scheduling. Also supports filtering and
 * integration with external user profile service.
 * </p>
 * 
 * @author APAP Team 5
 * @version 1.0.0
 * @see PropertyRestServiceImpl
 */
public interface PropertyRestService {
    
    /**
     * Counts the total number of properties in the system.
     * 
     * @return total count of properties
     */
    long countAllProperties();
    
    /**
     * Retrieves all properties without any filtering.
     * 
     * @return list of all properties
     */
    List<PropertyResponseDTO> getAllProperties();
    
    /**
     * Retrieves properties with optional filtering and sorting.
     * 
     * @param name property name filter (partial match)
     * @param type property type filter (1=Hotel, 2=Resort, 3=Apartment)
     * @param status property active status filter
     * @param sortOrder sort order for results ("asc" or "desc")
     * @return filtered and sorted list of properties
     */
    List<PropertyResponseDTO> getAllPropertiesWithFilter(String name, Integer type, Integer status, String sortOrder);
    
    /**
     * Retrieves a property by its unique identifier.
     * 
     * @param id the property UUID
     * @return property details or null if not found
     */
    PropertyResponseDTO getPropertyByID(UUID id);
    
    /**
     * Retrieves detailed property information with room availability for given dates.
     * 
     * @param id the property UUID
     * @param checkInDate desired check-in date
     * @param checkOutDate desired check-out date
     * @return property details with availability information
     */
    PropertyResponseDTO getPropertyDetailByID(UUID id, LocalDate checkInDate, LocalDate checkOutDate);
    
    /**
     * Creates a new property in the system.
     * 
     * @param property the property creation request data
     * @return the created property details
     */
    PropertyResponseDTO createProperty(CreatePropertyRequestDTO property);
    
    /**
     * Updates an existing property.
     * 
     * @param property the property update request data
     * @return the updated property details
     */
    PropertyResponseDTO updateProperty(UpdatePropertyRequestDTO property);
    
    /**
     * Soft-deletes a property by its ID.
     * 
     * @param id the property UUID to delete
     * @return true if deletion was successful, false otherwise
     */
    boolean deletePropertyByID(UUID id);
    
    /**
     * Retrieves a room type by its unique identifier.
     * 
     * @param id the room type UUID
     * @return room type details or null if not found
     */
    RoomTypeResponseDTO getRoomType(UUID id);
    
    /**
     * Creates new room types for a property.
     * 
     * @param propertyID the property UUID to add room types to
     * @param roomTypeRequest list of room type creation requests
     * @return list of created room types
     */
    List<RoomTypeResponseDTO> createNewRoomType(UUID propertyID, List<CreateRoomTypeRequestDTO> roomTypeRequest);
    
    /**
     * Schedules maintenance for a specific room.
     * 
     * @param maintenanceRequest the maintenance scheduling request
     * @return the updated room details with maintenance dates
     */
    RoomResponseDTO createRoomMaintenance(CreateRoomMaintenanceRequestDTO maintenanceRequest);
    
    /**
     * Retrieves the current user's profile from external auth service.
     * Used for testing external API integration.
     * 
     * @return user profile data from external service
     */
    UserProfileDTO getUserProfile();
}
