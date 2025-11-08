package apap.ti._5.accomodation_2306221352_be.restservice;

import apap.ti._5.accomodation_2306221352_be.model.*;
import apap.ti._5.accomodation_2306221352_be.repository.AccommodationBookingRepository;
import apap.ti._5.accomodation_2306221352_be.repository.PropertyRepository;
import apap.ti._5.accomodation_2306221352_be.repository.RoomRepository;
import apap.ti._5.accomodation_2306221352_be.repository.RoomTypeRepository;
import apap.ti._5.accomodation_2306221352_be.restdto.request.property.CreatePropertyRequestDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.request.property.UpdatePropertyRequestDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.request.room.CreateRoomMaintenanceRequestDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.request.roomtype.CreateRoomTypeRequestDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.request.roomtype.UpdateRoomTypeRequestDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.response.property.PropertyResponseDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.response.room.RoomResponseDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.response.roomtype.RoomTypeResponseDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Property REST Service Tests")
class PropertyRestServiceTest {

    @Mock
    private PropertyRepository propertyRepository;

    @Mock
    private RoomTypeRepository roomTypeRepository;

    @Mock
    private RoomRepository roomRepository;

    @Mock
    private AccommodationBookingRepository bookingRepository;

    @InjectMocks
    private PropertyRestServiceImpl propertyService;

    private Property property;
    private RoomType roomType;
    private Room room;
    private CreatePropertyRequestDTO createRequest;
    private UpdatePropertyRequestDTO updateRequest;
    private CreateRoomMaintenanceRequestDTO maintenanceRequest;
    private UUID ownerId;

    @BeforeEach
    void setUp() {
        // Initialize UUIDs
        ownerId = UUID.randomUUID();

        // Initialize Property
        property = Property.builder()
                .propertyID("APT-1234-001")
                .propertyName("Test Apartment")
                .type(3)
                .address("Jl. Test No. 123")
                .province(31)
                .description("Test property")
                .totalRoom(5)
                .activeStatus(1)
                .income(0)
                .ownerName("Owner Name")
                .ownerID(ownerId)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        // Initialize RoomType
        roomType = RoomType.builder()
                .roomTypeID("001-Deluxe-1")
                .name("Deluxe")
                .price((int) 500000L)
                .capacity(2)
                .facility("AC, TV, WiFi")
                .floor(1)
                .property(property)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        // Initialize Room
        room = Room.builder()
                .roomID("APT-1234-001-101")
                .roomNumber("101")
                .activeRoom(1)
                .availabilityStatus(1)
                .roomType(roomType)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        // Link Room to RoomType
        List<Room> rooms = new ArrayList<>();
        rooms.add(room);
        roomType.setListRoom(rooms);

        // Link RoomType to Property
        List<RoomType> roomTypes = new ArrayList<>();
        roomTypes.add(roomType);
        property.setListRoomType(roomTypes);
    }

    @Test
    @DisplayName("Should retrieve all properties successfully")
    void testGetAllProperties_Success() {
        // Arrange
        List<Property> properties = new ArrayList<>();
        properties.add(property);

        when(propertyRepository.findAll()).thenReturn(properties);

        // Act
        List<PropertyResponseDTO> result = propertyService.getAllProperties();

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(propertyRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Should retrieve property by ID successfully")
    void testGetPropertyByID_Success() {
        // Arrange
        when(propertyRepository.findById("APT-1234-001")).thenReturn(Optional.of(property));

        // Act
        PropertyResponseDTO result = propertyService.getPropertyByID("APT-1234-001");

        // Assert
        assertNotNull(result);
        assertEquals("APT-1234-001", result.getPropertyID());
        verify(propertyRepository, times(1)).findById("APT-1234-001");
    }

    @Test
    @DisplayName("Should return null when property not found by ID")
    void testGetPropertyByID_NotFound() {
        // Arrange
        when(propertyRepository.findById("INVALID")).thenReturn(Optional.empty());

        // Act
        PropertyResponseDTO result = propertyService.getPropertyByID("INVALID");

        // Assert
        assertNull(result);
        verify(propertyRepository, times(1)).findById("INVALID");
    }

    @Test
    @DisplayName("Should retrieve property detail with bookings check successfully")
    void testGetPropertyDetailByID_Success() {
        // Arrange
        when(propertyRepository.findById("APT-1234-001")).thenReturn(Optional.of(property));
        when(bookingRepository.countOverlappingBookings(anyString(), any(), any())).thenReturn(0L);

        // Act
        PropertyResponseDTO result = propertyService.getPropertyDetailByID(
                "APT-1234-001",
                LocalDate.of(2025, 12, 1),
                LocalDate.of(2025, 12, 2)
        );

        // Assert
        assertNotNull(result);
        assertEquals("APT-1234-001", result.getPropertyID());
        verify(propertyRepository, times(1)).findById("APT-1234-001");
    }

    @Test
    @DisplayName("Should throw exception when property detail not found")
    void testGetPropertyDetailByID_NotFound() {
        // Arrange
        when(propertyRepository.findById("INVALID")).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () ->
                propertyService.getPropertyDetailByID("INVALID", LocalDate.now(), LocalDate.now().plusDays(1))
        );
        verify(propertyRepository, times(1)).findById("INVALID");
    }

    // @Test
    // @DisplayName("Should create property with room types successfully")
    // void testCreateProperty_Success() {
    //     // Arrange
    //     createRequest = new CreatePropertyRequestDTO();
    //     createRequest.setPropertyName("New Apartment");
    //     createRequest.setType(3);
    //     createRequest.setAddress("Jl. New No. 456");
    //     createRequest.setProvince(31);
    //     createRequest.setDescription("New property");
    //     createRequest.setOwnerName("Owner");
    //     createRequest.setOwnerID(ownerId);

    //     List<CreateRoomTypeRequestDTO> roomTypes = new ArrayList<>();
    //     CreateRoomTypeRequestDTO roomTypeReq = new CreateRoomTypeRequestDTO();
    //     roomTypeReq.setName("Deluxe");
    //     roomTypeReq.setPrice((int) 500000L);
    //     roomTypeReq.setCapacity(2);
    //     roomTypeReq.setFloor(1);
    //     roomTypeReq.setQuantityRooms(5);
    //     roomTypeReq.setDescription("Deluxe room");
    //     roomTypeReq.setFacility("AC, TV");
    //     roomTypes.add(roomTypeReq);
    //     createRequest.setRoomTypes(roomTypes);

    //     when(propertyRepository.count()).thenReturn(1L);
    //     when(propertyRepository.save(any())).thenReturn(property);
    //     when(roomTypeRepository.save(any())).thenReturn(roomType);
    //     when(roomRepository.save(any())).thenReturn(room);

    //     // Act
    //     PropertyResponseDTO result = propertyService.createProperty(createRequest);

    //     // Assert
    //     assertNotNull(result);
    //     verify(propertyRepository, times(2)).save(any());
    //     verify(roomTypeRepository, times(1)).save(any());
    // }

    // @Test
    // @DisplayName("Should throw exception when creating property with duplicate floor")
    // void testCreateProperty_DuplicateFloor() {
    //     // Arrange
    //     createRequest = new CreatePropertyRequestDTO();
    //     List<CreateRoomTypeRequestDTO> roomTypes = new ArrayList<>();

    //     CreateRoomTypeRequestDTO roomType1 = new CreateRoomTypeRequestDTO();
    //     roomType1.setName("Deluxe");
    //     roomType1.setFloor(1);
    //     roomTypes.add(roomType1);

    //     CreateRoomTypeRequestDTO roomType2 = new CreateRoomTypeRequestDTO();
    //     roomType2.setName("Standard");
    //     roomType2.setFloor(1);
    //     roomTypes.add(roomType2);

    //     createRequest.setRoomTypes(roomTypes);

    //     // Act & Assert
    //     assertThrows(IllegalArgumentException.class, () ->
    //             propertyService.createProperty(createRequest)
    //     );
    // }

    @Test
    @DisplayName("Should update property successfully")
    void testUpdateProperty_Success() {
        // Arrange
        updateRequest = new UpdatePropertyRequestDTO();
        updateRequest.setPropertyID("APT-1234-001");
        updateRequest.setPropertyName("Updated Apartment");
        updateRequest.setAddress("Jl. Updated");
        updateRequest.setDescription("Updated");
        updateRequest.setRoomTypes(new ArrayList<>());

        when(propertyRepository.findById("APT-1234-001")).thenReturn(Optional.of(property));
        when(propertyRepository.save(any())).thenReturn(property);

        // Act
        PropertyResponseDTO result = propertyService.updateProperty(updateRequest);

        // Assert
        assertNotNull(result);
        verify(propertyRepository, times(1)).findById("APT-1234-001");
        verify(propertyRepository, times(1)).save(any());
    }

    @Test
    @DisplayName("Should throw exception when updating non-existent property")
    void testUpdateProperty_NotFound() {
        // Arrange
        updateRequest = new UpdatePropertyRequestDTO();
        updateRequest.setPropertyID("INVALID");

        when(propertyRepository.findById("INVALID")).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () ->
                propertyService.updateProperty(updateRequest)
        );
        verify(propertyRepository, times(1)).findById("INVALID");
    }

    // @Test
    // @DisplayName("Should delete property successfully when no active bookings")
    // void testDeletePropertyByID_Success() {
    //     // Arrange
    //     when(propertyRepository.findById("APT-1234-001")).thenReturn(Optional.of(property));
    //     when(bookingRepository.countActiveBookings("APT-1234-001", LocalDateTime.now())).thenReturn(0L);
    //     when(propertyRepository.save(any())).thenReturn(property);
    //     when(roomRepository.save(any())).thenReturn(room);

    //     // Act
    //     boolean result = propertyService.deletePropertyByID("APT-1234-001");

    //     // Assert
    //     assertTrue(result);
    //     verify(propertyRepository, times(1)).findById("APT-1234-001");
    //     verify(bookingRepository, times(1)).countActiveBookings("APT-1234-001", LocalDateTime.now());
    //     verify(propertyRepository, times(1)).save(property);
    // }

    @Test
    @DisplayName("Should return false when deleting non-existent property")
    void testDeletePropertyByID_NotFound() {
        // Arrange
        when(propertyRepository.findById("INVALID")).thenReturn(Optional.empty());

        // Act
        boolean result = propertyService.deletePropertyByID("INVALID");

        // Assert
        assertFalse(result);
        verify(propertyRepository, times(1)).findById("INVALID");
    }

    // @Test
    // @DisplayName("Should return false when property has active bookings")
    // void testDeletePropertyByID_HasActiveBookings() {
    //     // Arrange
    //     when(propertyRepository.findById("APT-1234-001")).thenReturn(Optional.of(property));
    //     when(bookingRepository.countActiveBookings("APT-1234-001", LocalDateTime.now())).thenReturn(1L);

    //     // Act
    //     boolean result = propertyService.deletePropertyByID("APT-1234-001");

    //     // Assert
    //     assertFalse(result);
    //     verify(propertyRepository, times(1)).findById("APT-1234-001");
    //     verify(bookingRepository, times(1)).countActiveBookings("APT-1234-001", LocalDateTime.now());
    // }

    // @Test
    // @DisplayName("Should create new room type successfully")
    // void testCreateNewRoomType_Success() {
    //     // Arrange
    //     List<CreateRoomTypeRequestDTO> roomTypeRequests = new ArrayList<>();
    //     CreateRoomTypeRequestDTO roomTypeReq = new CreateRoomTypeRequestDTO();
    //     roomTypeReq.setName("Standard");
    //     roomTypeReq.setPrice((int) 300000L);
    //     roomTypeReq.setCapacity(1);
    //     roomTypeReq.setFloor(2);
    //     roomTypeReq.setQuantityRooms(3);
    //     roomTypeReq.setDescription("Standard room");
    //     roomTypeReq.setFacility("AC");
    //     roomTypeRequests.add(roomTypeReq);

    //     when(propertyRepository.findById("APT-1234-001")).thenReturn(Optional.of(property));
    //     when(propertyRepository.count()).thenReturn(1L);
    //     when(roomTypeRepository.save(any())).thenReturn(roomType);
    //     when(roomRepository.save(any())).thenReturn(room);
    //     when(propertyRepository.save(any())).thenReturn(property);

    //     // Act
    //     List<RoomTypeResponseDTO> result = propertyService.createNewRoomType("APT-1234-001", roomTypeRequests);

    //     // Assert
    //     assertNotNull(result);
    //     verify(propertyRepository, times(1)).findById("APT-1234-001");
    //     verify(roomTypeRepository, times(1)).save(any());
    //     verify(roomRepository, times(3)).save(any());
    // }

    @Test
    @DisplayName("Should throw exception when creating room type for non-existent property")
    void testCreateNewRoomType_PropertyNotFound() {
        // Arrange
        List<CreateRoomTypeRequestDTO> roomTypeRequests = new ArrayList<>();
        CreateRoomTypeRequestDTO roomTypeReq = new CreateRoomTypeRequestDTO();
        roomTypeReq.setName("Standard");
        roomTypeRequests.add(roomTypeReq);

        when(propertyRepository.findById("INVALID")).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(Exception.class, () ->
                propertyService.createNewRoomType("INVALID", roomTypeRequests)
        );
        verify(propertyRepository, times(1)).findById("INVALID");
    }

    @Test
    @DisplayName("Should create room maintenance successfully")
    void testCreateRoomMaintenance_Success() {
        // Arrange
        maintenanceRequest = new CreateRoomMaintenanceRequestDTO();
        maintenanceRequest.setRoomID("APT-1234-001-101");
        maintenanceRequest.setMaintenanceStart(LocalDateTime.of(2025, 12, 5, 10, 0));
        maintenanceRequest.setMaintenanceEnd(LocalDateTime.of(2025, 12, 6, 10, 0));

        when(roomRepository.findById("APT-1234-001-101")).thenReturn(Optional.of(room));
        when(roomRepository.countOverlappingBookingsForRoom(anyString(), any(), any())).thenReturn(0L);
        when(roomRepository.save(any())).thenReturn(room);

        // Act
        RoomResponseDTO result = propertyService.createRoomMaintenance(maintenanceRequest);

        // Assert
        assertNotNull(result);
        verify(roomRepository, times(1)).findById("APT-1234-001-101");
        verify(roomRepository, times(1)).save(any());
    }

    @Test
    @DisplayName("Should throw exception when room not found for maintenance")
    void testCreateRoomMaintenance_RoomNotFound() {
        // Arrange
        maintenanceRequest = new CreateRoomMaintenanceRequestDTO();
        maintenanceRequest.setRoomID("INVALID");
        maintenanceRequest.setMaintenanceStart(LocalDateTime.of(2025, 12, 5, 10, 0));
        maintenanceRequest.setMaintenanceEnd(LocalDateTime.of(2025, 12, 6, 10, 0));

        when(roomRepository.findById("INVALID")).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () ->
                propertyService.createRoomMaintenance(maintenanceRequest)
        );
        verify(roomRepository, times(1)).findById("INVALID");
    }

    @Test
    @DisplayName("Should throw exception when maintenance period conflicts with bookings")
    void testCreateRoomMaintenance_ConflictingBooking() {
        // Arrange
        maintenanceRequest = new CreateRoomMaintenanceRequestDTO();
        maintenanceRequest.setRoomID("APT-1234-001-101");
        maintenanceRequest.setMaintenanceStart(LocalDateTime.of(2025, 12, 5, 10, 0));
        maintenanceRequest.setMaintenanceEnd(LocalDateTime.of(2025, 12, 6, 10, 0));

        when(roomRepository.findById("APT-1234-001-101")).thenReturn(Optional.of(room));
        when(roomRepository.countOverlappingBookingsForRoom(anyString(), any(), any())).thenReturn(1L);

        // Act & Assert
        assertThrows(Exception.class, () ->
                propertyService.createRoomMaintenance(maintenanceRequest)
        );
    }

    @Test
    @DisplayName("Should count all properties successfully")
    void testCountAllProperties() {
        // Arrange
        when(propertyRepository.count()).thenReturn(5L);

        // Act
        long count = propertyService.countAllProperties();

        // Assert
        assertEquals(5L, count);
        verify(propertyRepository, times(1)).count();
    }


    @Test
    @DisplayName("Should create new room type successfully")
    void testCreateNewRoomType_Success() {
        // Arrange
        List<CreateRoomTypeRequestDTO> roomTypeRequests = new ArrayList<>();
        CreateRoomTypeRequestDTO roomTypeReq = new CreateRoomTypeRequestDTO();
        roomTypeReq.setName("Standard");
        roomTypeReq.setPrice(300000);
        roomTypeReq.setCapacity(1);
        roomTypeReq.setFloor(2);
        roomTypeReq.setQuantityRooms(3);
        roomTypeReq.setDescription("Standard room with basic facilities");
        roomTypeReq.setFacility("AC, Fan");
        roomTypeRequests.add(roomTypeReq);

        RoomType savedRoomType = RoomType.builder()
                .roomTypeID("001-Standard-2")
                .name("Standard")
                .price(300000)
                .description("Standard room with basic facilities")
                .capacity(1)
                .facility("AC, Fan")
                .floor(2)
                .property(property)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        Room savedRoom = Room.builder()
                .roomID("APT-1234-001-201")
                .roomNumber("201")
                .activeRoom(1)
                .availabilityStatus(1)
                .roomType(savedRoomType)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(propertyRepository.findById("APT-1234-001")).thenReturn(Optional.of(property));
        when(propertyRepository.count()).thenReturn(1L);
        when(roomTypeRepository.save(any())).thenReturn(savedRoomType);
        when(roomRepository.save(any())).thenReturn(savedRoom);
        when(propertyRepository.save(any())).thenReturn(property);

        // Act
        List<RoomTypeResponseDTO> result = propertyService.createNewRoomType("APT-1234-001", roomTypeRequests);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Standard", result.get(0).getName());
        assertEquals(2, result.get(0).getFloor());
        verify(propertyRepository, times(1)).findById("APT-1234-001");
        verify(propertyRepository, times(1)).count();
        verify(roomTypeRepository, times(1)).save(any());
        verify(roomRepository, times(3)).save(any()); // 3 rooms created
        verify(propertyRepository, times(1)).save(any()); // Save property with updated total rooms
    }

    @Test
    @DisplayName("Should throw exception when adding room type to inactive property")
    void testCreateNewRoomType_InactiveProperty() {
        // Arrange
        property.setActiveStatus(0);
        List<CreateRoomTypeRequestDTO> roomTypeRequests = new ArrayList<>();
        CreateRoomTypeRequestDTO roomTypeReq = new CreateRoomTypeRequestDTO();
        roomTypeReq.setName("Standard");
        roomTypeReq.setFloor(2);
        roomTypeRequests.add(roomTypeReq);

        when(propertyRepository.findById("APT-1234-001")).thenReturn(Optional.of(property));

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () ->
                propertyService.createNewRoomType("APT-1234-001", roomTypeRequests)
        );
        verify(propertyRepository, times(1)).findById("APT-1234-001");
    }

    @Test
    @DisplayName("Should throw exception when adding room type with duplicate floor in request")
    void testCreateNewRoomType_DuplicateFloorInRequest() {
        // Arrange
        List<CreateRoomTypeRequestDTO> roomTypeRequests = new ArrayList<>();
        
        CreateRoomTypeRequestDTO roomTypeReq1 = new CreateRoomTypeRequestDTO();
        roomTypeReq1.setName("Deluxe");
        roomTypeReq1.setFloor(2);
        roomTypeRequests.add(roomTypeReq1);

        CreateRoomTypeRequestDTO roomTypeReq2 = new CreateRoomTypeRequestDTO();
        roomTypeReq2.setName("Premium");
        roomTypeReq2.setFloor(2);
        roomTypeRequests.add(roomTypeReq2);

        when(propertyRepository.findById("APT-1234-001")).thenReturn(Optional.of(property));

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () ->
                propertyService.createNewRoomType("APT-1234-001", roomTypeRequests)
        );
        verify(propertyRepository, times(1)).findById("APT-1234-001");
    }

    @Test
    @DisplayName("Should throw exception when adding duplicate room type that already exists in property")
    void testCreateNewRoomType_DuplicateWithExisting() {
        // Arrange
        List<CreateRoomTypeRequestDTO> roomTypeRequests = new ArrayList<>();
        CreateRoomTypeRequestDTO roomTypeReq = new CreateRoomTypeRequestDTO();
        roomTypeReq.setName("Deluxe");
        roomTypeReq.setFloor(1);
        roomTypeReq.setPrice(500000);
        roomTypeReq.setCapacity(2);
        roomTypeReq.setDescription("Deluxe room");
        roomTypeReq.setFacility("AC, TV");
        roomTypeReq.setQuantityRooms(2);
        roomTypeRequests.add(roomTypeReq);

        when(propertyRepository.findById("APT-1234-001")).thenReturn(Optional.of(property));

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () ->
                propertyService.createNewRoomType("APT-1234-001", roomTypeRequests)
        );
        verify(propertyRepository, times(1)).findById("APT-1234-001");
    }

    @Test
    @DisplayName("Should create multiple room types successfully")
    void testCreateNewRoomType_MultipleRoomTypes() {
        // Arrange
        List<CreateRoomTypeRequestDTO> roomTypeRequests = new ArrayList<>();
        
        CreateRoomTypeRequestDTO roomTypeReq1 = new CreateRoomTypeRequestDTO();
        roomTypeReq1.setName("Standard");
        roomTypeReq1.setPrice(300000);
        roomTypeReq1.setCapacity(1);
        roomTypeReq1.setFloor(2);
        roomTypeReq1.setQuantityRooms(2);
        roomTypeReq1.setDescription("Standard room");
        roomTypeReq1.setFacility("AC");
        roomTypeRequests.add(roomTypeReq1);

        CreateRoomTypeRequestDTO roomTypeReq2 = new CreateRoomTypeRequestDTO();
        roomTypeReq2.setName("Premium");
        roomTypeReq2.setPrice(600000);
        roomTypeReq2.setCapacity(3);
        roomTypeReq2.setFloor(3);
        roomTypeReq2.setQuantityRooms(2);
        roomTypeReq2.setDescription("Premium room");
        roomTypeReq2.setFacility("AC, TV, Mini Bar");
        roomTypeRequests.add(roomTypeReq2);

        RoomType savedRoomType1 = RoomType.builder()
                .roomTypeID("001-Standard-2")
                .name("Standard")
                .price(300000)
                .floor(2)
                .property(property)
                .build();

        RoomType savedRoomType2 = RoomType.builder()
                .roomTypeID("001-Premium-3")
                .name("Premium")
                .price(600000)
                .floor(3)
                .property(property)
                .build();

        Room room1 = Room.builder()
                .roomID("APT-1234-001-201")
                .roomNumber("201")
                .roomType(savedRoomType1)
                .activeRoom(1)
                .build();

        Room room2 = Room.builder()
                .roomID("APT-1234-001-301")
                .roomNumber("301")
                .roomType(savedRoomType2)
                .activeRoom(1)
                .build();

        when(propertyRepository.findById("APT-1234-001")).thenReturn(Optional.of(property));
        when(propertyRepository.count()).thenReturn(1L);
        when(roomTypeRepository.save(any())).thenReturn(savedRoomType1).thenReturn(savedRoomType2);
        when(roomRepository.save(any())).thenReturn(room1).thenReturn(room2);
        when(propertyRepository.save(any())).thenReturn(property);

        // Act
        List<RoomTypeResponseDTO> result = propertyService.createNewRoomType("APT-1234-001", roomTypeRequests);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(propertyRepository, times(1)).findById("APT-1234-001");
        verify(roomTypeRepository, times(2)).save(any());
        verify(roomRepository, times(4)).save(any()); // 2 rooms for each type
        verify(propertyRepository, times(2)).save(any()); // Save property after each room type
    }

}