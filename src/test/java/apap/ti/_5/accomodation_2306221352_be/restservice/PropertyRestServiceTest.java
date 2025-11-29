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
import org.springframework.data.domain.Sort;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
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
    private LocalDateTime fixedTime;

    @BeforeEach
    void setUp() {
        // Initialize UUIDs
        ownerId = UUID.randomUUID();
        fixedTime = LocalDateTime.now();

        // Initialize Property
        property = Property.builder()
                .propertyID(UUID.randomUUID())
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
                .createdAt(fixedTime)
                .updatedAt(fixedTime)
                .build();

        // Initialize RoomType
        roomType = RoomType.builder()
                .roomTypeID(UUID.randomUUID())
                .name("Deluxe")
                .price(500000)
                .capacity(2)
                .facility("AC, TV, WiFi")
                .floor(1)
                .property(property)
                .createdAt(fixedTime)
                .updatedAt(fixedTime)
                .build();

        // Initialize Room
        room = Room.builder()
                .roomID(UUID.randomUUID())
                .roomNumber("101")
                .activeRoom(1)
                .availabilityStatus(1)
                .roomType(roomType)
                .createdAt(fixedTime)
                .updatedAt(fixedTime)
                .build();

        // Link Room to RoomType
        List<Room> rooms = new ArrayList<>();
        rooms.add(room);
        roomType.setListRoom(rooms);

        // Link RoomType to Property
        List<RoomType> roomTypes = new ArrayList<>();
        roomTypes.add(roomType);
        property.setListRoomType(roomTypes);

        // Initialize DTOs
        createRequest = new CreatePropertyRequestDTO();
        updateRequest = new UpdatePropertyRequestDTO();
        maintenanceRequest = new CreateRoomMaintenanceRequestDTO();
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
    @DisplayName("Should retrieve all properties with filter and sort successfully")
    void testGetAllPropertiesWithFilter_Success() {
        // Arrange
        List<Property> properties = new ArrayList<>();
        properties.add(property);
        
        Sort sort = Sort.by(Sort.Direction.DESC, "updatedAt");

        when(propertyRepository.findByNameTypeAndStatus(anyString(), anyInt(), anyInt(), any(Sort.class)))
            .thenReturn(properties);

        // Act
        List<PropertyResponseDTO> result = propertyService.getAllPropertiesWithFilter("Test", 3, 1, "DESC");

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Test Apartment", result.get(0).getPropertyName());
        verify(propertyRepository, times(1)).findByNameTypeAndStatus("Test", 3, 1, sort);
    }

    @Test
    @DisplayName("Should retrieve property by ID successfully")
    void testGetPropertyByID_Success() {
        // Arrange
        when(propertyRepository.findById(property.getPropertyID())).thenReturn(Optional.of(property));

        // Act
        PropertyResponseDTO result = propertyService.getPropertyByID(property.getPropertyID());

        // Assert
        assertNotNull(result);
        assertEquals(property.getPropertyID(), result.getPropertyID());
        verify(propertyRepository, times(1)).findById(property.getPropertyID());
    }

    @Test
    @DisplayName("Should return null when property not found by ID")
    void testGetPropertyByID_NotFound() {
        // Arrange
        UUID invalidId = UUID.randomUUID();
        when(propertyRepository.findById(invalidId)).thenReturn(Optional.empty());

        // Act
        PropertyResponseDTO result = propertyService.getPropertyByID(invalidId);

        // Assert
        assertNull(result);
        verify(propertyRepository, times(1)).findById(invalidId);
    }

    @Test
    @DisplayName("Should retrieve property detail with bookings check successfully")
    void testGetPropertyDetailByID_Success() {
        // Arrange
        when(propertyRepository.findById(property.getPropertyID())).thenReturn(Optional.of(property));
        when(bookingRepository.countOverlappingBookings(any(UUID.class), any(), any())).thenReturn(0L);

        // Act
        PropertyResponseDTO result = propertyService.getPropertyDetailByID(
                property.getPropertyID(),
                LocalDate.of(2025, 12, 1),
                LocalDate.of(2025, 12, 2)
        );

        // Assert
        assertNotNull(result);
        assertEquals(property.getPropertyID(), result.getPropertyID());
        // Check availability logic
        assertEquals(1, result.getListRoomType().get(0).getRooms().get(0).getAvailabilityStatus());
        verify(propertyRepository, times(1)).findById(property.getPropertyID());
        verify(bookingRepository, times(1)).countOverlappingBookings(any(UUID.class), any(), any());
    }

    @Test
    @DisplayName("Should throw exception when property detail not found")
    void testGetPropertyDetailByID_NotFound() {
        // Arrange
        UUID invalidId = UUID.randomUUID();
        when(propertyRepository.findById(invalidId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () ->
                propertyService.getPropertyDetailByID(invalidId, LocalDate.now(), LocalDate.now().plusDays(1))
        );
        verify(propertyRepository, times(1)).findById(invalidId);
    }

    @Test
    @DisplayName("Should retrieve room type by ID successfully")
    void testGetRoomType_Success() {
        // Arrange
        when(roomTypeRepository.findById("001-Deluxe-1")).thenReturn(Optional.of(roomType));

        // Act
        RoomTypeResponseDTO result = propertyService.getRoomType("001-Deluxe-1");

        // Assert
        assertNotNull(result);
        assertEquals("Deluxe", result.getName());
        verify(roomTypeRepository, times(1)).findById("001-Deluxe-1");
    }

    @Test
    @DisplayName("Should throw exception when room type not found by ID")
    void testGetRoomType_NotFound() {
        // Arrange
        when(roomTypeRepository.findById("INVALID")).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () ->
            propertyService.getRoomType("INVALID")
        );
        verify(roomTypeRepository, times(1)).findById("INVALID");
    }


    @Test
    @DisplayName("Should create property with room types successfully")
    void testCreateProperty_Success() {
        // Arrange
        createRequest = new CreatePropertyRequestDTO();
        createRequest.setPropertyName("New Apartment");
        createRequest.setType(3);
        createRequest.setAddress("Jl. New No. 456");
        createRequest.setProvince(31);
        createRequest.setDescription("New property");
        createRequest.setOwnerName("Owner");
        createRequest.setOwnerID(ownerId);

        List<CreateRoomTypeRequestDTO> roomTypes = new ArrayList<>();
        CreateRoomTypeRequestDTO roomTypeReq = new CreateRoomTypeRequestDTO();
        roomTypeReq.setName("Deluxe");
        roomTypeReq.setPrice(500000);
        roomTypeReq.setCapacity(2);
        roomTypeReq.setFloor(1);
        roomTypeReq.setQuantityRooms(5);
        roomTypeReq.setDescription("Deluxe room");
        roomTypeReq.setFacility("AC, TV");
        roomTypes.add(roomTypeReq);
        createRequest.setRoomTypes(roomTypes);

        // Mock ID generation
        when(propertyRepository.count()).thenReturn(0L).thenReturn(1L); 
        
        // Mock saving process
        when(propertyRepository.save(any(Property.class))).thenReturn(property);
        when(roomTypeRepository.save(any(RoomType.class))).thenReturn(roomType);
        when(roomRepository.save(any(Room.class))).thenReturn(room);

        // Act
        PropertyResponseDTO result = propertyService.createProperty(createRequest);

        // Assert
        assertNotNull(result);
        verify(propertyRepository, times(2)).save(any(Property.class)); // Once for property, once for property with room types linked
        verify(roomTypeRepository, times(2)).save(any(RoomType.class)); // Once for roomtype, once for roomtype with rooms linked
        verify(roomRepository, times(5)).save(any(Room.class)); // 5 rooms created
        verify(propertyRepository, times(2)).count(); // Called for ID generation
    }

    @Test
    @DisplayName("Should throw exception when creating property with duplicate floor in request")
    void testCreateProperty_DuplicateFloor() {
        // Arrange
        createRequest = new CreatePropertyRequestDTO();
        List<CreateRoomTypeRequestDTO> roomTypes = new ArrayList<>();

        CreateRoomTypeRequestDTO roomType1 = new CreateRoomTypeRequestDTO();
        roomType1.setName("Deluxe");
        roomType1.setFloor(1);
        roomTypes.add(roomType1);

        CreateRoomTypeRequestDTO roomType2 = new CreateRoomTypeRequestDTO();
        roomType2.setName("Deluxe");
        roomType2.setFloor(1);
        roomTypes.add(roomType2);

        createRequest.setRoomTypes(roomTypes);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () ->
                propertyService.createProperty(createRequest)
        );
    }

    @Test
    @DisplayName("Should update property (no room types) successfully")
    void testUpdateProperty_Success() {
        // Arrange
        updateRequest = new UpdatePropertyRequestDTO();
        updateRequest.setPropertyID("APT-1234-001");
        updateRequest.setPropertyName("Updated Apartment");
        updateRequest.setAddress("Jl. Updated");
        updateRequest.setDescription("Updated");
        updateRequest.setRoomTypes(new ArrayList<>()); // Empty list

        Property updatedProperty = property.toBuilder().propertyName("Updated Apartment").build();

        when(propertyRepository.findById("APT-1234-001")).thenReturn(Optional.of(property));
        when(propertyRepository.save(any(Property.class))).thenReturn(updatedProperty);

        // Act
        PropertyResponseDTO result = propertyService.updateProperty(updateRequest);

        // Assert
        assertNotNull(result);
        assertEquals("Updated Apartment", result.getPropertyName());
        verify(propertyRepository, times(1)).findById("APT-1234-001");
        verify(propertyRepository, times(1)).save(any(Property.class));
        verify(roomTypeRepository, never()).save(any()); // No room types updated
    }

    @Test
    @DisplayName("Should update property and its room types successfully")
    void testUpdateProperty_WithRoomTypeUpdate_Success() {
        // Arrange
        UpdateRoomTypeRequestDTO roomTypeUpdate = new UpdateRoomTypeRequestDTO();
        roomTypeUpdate.setRoomTypeID("001-Deluxe-1");
        roomTypeUpdate.setCapacity(3);
        roomTypeUpdate.setPrice(600000);
        roomTypeUpdate.setDescription("Updated description");
        roomTypeUpdate.setFacility("AC, TV, WiFi, Mini Bar");

        updateRequest = new UpdatePropertyRequestDTO();
        updateRequest.setPropertyID("APT-1234-001");
        updateRequest.setPropertyName("Updated Apartment");
        updateRequest.setAddress("Jl. Updated");
        updateRequest.setDescription("Updated");
        updateRequest.setRoomTypes(Collections.singletonList(roomTypeUpdate));

        Property updatedProperty = property.toBuilder().propertyName("Updated Apartment").build();
        RoomType updatedRoomType = roomType.toBuilder().capacity(3).price(600000).build();

        when(propertyRepository.findById("APT-1234-001")).thenReturn(Optional.of(property));
        when(propertyRepository.save(any(Property.class))).thenReturn(updatedProperty);
        when(roomTypeRepository.findById("001-Deluxe-1")).thenReturn(Optional.of(roomType));
        when(roomTypeRepository.save(any(RoomType.class))).thenReturn(updatedRoomType);

        // Act
        PropertyResponseDTO result = propertyService.updateProperty(updateRequest);

        // Assert
        assertNotNull(result);
        assertEquals("Updated Apartment", result.getPropertyName());
        verify(propertyRepository, times(1)).findById("APT-1234-001");
        verify(propertyRepository, times(1)).save(any(Property.class));
        verify(roomTypeRepository, times(1)).findById("001-Deluxe-1");
        verify(roomTypeRepository, times(1)).save(any(RoomType.class));
    }


    @Test
    @DisplayName("Should throw exception when updating non-existent property")
    void testUpdateProperty_PropertyNotFound() {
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

    @Test
    @DisplayName("Should throw exception when updating non-existent room type")
    void testUpdateProperty_RoomTypeNotFound() {
        // Arrange
        UpdateRoomTypeRequestDTO roomTypeUpdate = new UpdateRoomTypeRequestDTO();
        roomTypeUpdate.setRoomTypeID("INVALID-ROOMTYPE");

        updateRequest = new UpdatePropertyRequestDTO();
        updateRequest.setPropertyID("APT-1234-001");
        updateRequest.setRoomTypes(Collections.singletonList(roomTypeUpdate));

        when(propertyRepository.findById("APT-1234-001")).thenReturn(Optional.of(property));
        when(roomTypeRepository.findById("INVALID-ROOMTYPE")).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () ->
            propertyService.updateProperty(updateRequest)
        );

        // Assert
        verify(propertyRepository, times(1)).findById("APT-1234-001");
        verify(propertyRepository, times(1)).save(any(Property.class)); // Property update happens first
        verify(roomTypeRepository, times(1)).findById("INVALID-ROOMTYPE");
        verify(roomTypeRepository, never()).save(any(RoomType.class));
    }

    @Test
    @DisplayName("Should delete property successfully when no active bookings")
    void testDeletePropertyByID_Success() {
        // Arrange
        when(propertyRepository.findById("APT-1234-001")).thenReturn(Optional.of(property));
        when(bookingRepository.countActiveBookings(eq("APT-1234-001"), any(LocalDateTime.class))).thenReturn(0L);
        when(propertyRepository.save(any(Property.class))).thenReturn(property);
        when(roomRepository.save(any(Room.class))).thenReturn(room);

        // Act
        boolean result = propertyService.deletePropertyByID("APT-1234-001");

        // Assert
        assertTrue(result);
        assertEquals(0, property.getActiveStatus()); // Check status is set to 0
        assertEquals(0, room.getActiveRoom()); // Check room status is set to 0
        verify(propertyRepository, times(1)).findById("APT-1234-001");
        verify(bookingRepository, times(1)).countActiveBookings(eq("APT-1234-001"), any(LocalDateTime.class));
        verify(propertyRepository, times(1)).save(property);
        verify(roomRepository, times(1)).save(room); // 1 room in setup
    }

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
        verify(bookingRepository, never()).countActiveBookings(anyString(), any());
    }

    @Test
    @DisplayName("Should return false when property has active bookings")
    void testDeletePropertyByID_HasActiveBookings() {
        // Arrange
        when(propertyRepository.findById("APT-1234-001")).thenReturn(Optional.of(property));
        when(bookingRepository.countActiveBookings(eq("APT-1234-001"), any(LocalDateTime.class))).thenReturn(1L);

        // Act
        boolean result = propertyService.deletePropertyByID("APT-1234-001");

        // Assert
        assertFalse(result);
        assertEquals(1, property.getActiveStatus()); // Status remains 1
        verify(propertyRepository, times(1)).findById("APT-1234-001");
        verify(bookingRepository, times(1)).countActiveBookings(eq("APT-1234-001"), any(LocalDateTime.class));
        verify(propertyRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should return false when property is already inactive")
    void testDeletePropertyByID_AlreadyInactive() {
        // Arrange
        property.setActiveStatus(0);
        when(propertyRepository.findById("APT-1234-001")).thenReturn(Optional.of(property));

        // Act
        boolean result = propertyService.deletePropertyByID("APT-1234-001");

        // Assert
        assertFalse(result);
        verify(propertyRepository, times(1)).findById("APT-1234-001");
        verify(bookingRepository, never()).countActiveBookings(anyString(), any());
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
        roomTypeReq.setFloor(2); // New floor
        roomTypeReq.setQuantityRooms(3);
        roomTypeReq.setDescription("Standard room with basic facilities");
        roomTypeReq.setFacility("AC, Fan");
        roomTypeRequests.add(roomTypeReq);

        RoomType savedRoomType = RoomType.builder()
                .roomTypeID("001-Standard-2")
                .name("Standard")
                .floor(2)
                .property(property)
                .build();

        Room savedRoom = Room.builder()
                .roomID("APT-1234-001-201")
                .roomNumber("201")
                .roomType(savedRoomType)
                .build();

        when(propertyRepository.findById("APT-1234-001")).thenReturn(Optional.of(property));
        when(propertyRepository.count()).thenReturn(1L); // For roomTypeID generation
        when(roomTypeRepository.save(any(RoomType.class))).thenReturn(savedRoomType);
        when(roomRepository.save(any(Room.class))).thenReturn(savedRoom);
        when(propertyRepository.save(any(Property.class))).thenReturn(property);

        // Act
        List<RoomTypeResponseDTO> result = propertyService.createNewRoomType("APT-1234-001", roomTypeRequests);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Standard", result.get(0).getName());
        assertEquals(2, result.get(0).getFloor());
        verify(propertyRepository, times(1)).findById("APT-1234-001");
        verify(propertyRepository, times(1)).count();
        verify(roomTypeRepository, times(2)).save(any(RoomType.class)); // 1 for create, 1 for linking rooms
        verify(roomRepository, times(3)).save(any()); // 3 rooms created
        verify(propertyRepository, times(1)).save(any()); // Save property with updated total rooms
    }

    @Test
    @DisplayName("Should create multiple new room types successfully")
    void testCreateNewRoomType_MultipleRoomTypes() {
        // Arrange
        List<CreateRoomTypeRequestDTO> roomTypeRequests = new ArrayList<>();
        // Req 1
        CreateRoomTypeRequestDTO roomTypeReq1 = new CreateRoomTypeRequestDTO();
        roomTypeReq1.setName("Standard");
        roomTypeReq1.setFloor(2);
        roomTypeReq1.setQuantityRooms(2);
        roomTypeRequests.add(roomTypeReq1);
        // Req 2
        CreateRoomTypeRequestDTO roomTypeReq2 = new CreateRoomTypeRequestDTO();
        roomTypeReq2.setName("Premium");
        roomTypeReq2.setFloor(3);
        roomTypeReq2.setQuantityRooms(2);
        roomTypeRequests.add(roomTypeReq2);

        // Mocks for RoomType 1
        RoomType savedRoomType1 = RoomType.builder().roomTypeID("001-Standard-2").name("Standard").floor(2).property(property).build();
        Room room1 = Room.builder().roomID("APT-1234-001-201").roomType(savedRoomType1).build();
        
        // Mocks for RoomType 2
        RoomType savedRoomType2 = RoomType.builder().roomTypeID("001-Premium-3").name("Premium").floor(3).property(property).build();
        Room room2 = Room.builder().roomID("APT-1234-001-301").roomType(savedRoomType2).build();

        when(propertyRepository.findById("APT-1234-001")).thenReturn(Optional.of(property));
        when(propertyRepository.count()).thenReturn(1L); // Called twice, returns 1L each time
        
        // Mock save order
        when(roomTypeRepository.save(any(RoomType.class))).thenReturn(savedRoomType1).thenReturn(savedRoomType1) // First save, then update with rooms
                                                        .thenReturn(savedRoomType2).thenReturn(savedRoomType2); // Second save, then update with rooms
        when(roomRepository.save(any(Room.class))).thenReturn(room1).thenReturn(room1) // 2 rooms for type 1
                                                .thenReturn(room2).thenReturn(room2); // 2 rooms for type 2
        when(propertyRepository.save(any(Property.class))).thenReturn(property);

        // Act
        List<RoomTypeResponseDTO> result = propertyService.createNewRoomType("APT-1234-001", roomTypeRequests);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(propertyRepository, times(1)).findById("APT-1234-001");
        verify(propertyRepository, times(2)).count(); // Called once per new room type
        verify(roomTypeRepository, times(4)).save(any()); // 2 saves (create + update) per room type
        verify(roomRepository, times(4)).save(any()); // 2 rooms for each type
        verify(propertyRepository, times(2)).save(any()); // Save property after each room type
    }


    @Test
    @DisplayName("Should throw exception when creating room type for non-existent property")
    void testCreateNewRoomType_PropertyNotFound() {
        // Arrange
        List<CreateRoomTypeRequestDTO> roomTypeRequests = new ArrayList<>();
        when(propertyRepository.findById("INVALID")).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () ->
                propertyService.createNewRoomType("INVALID", roomTypeRequests)
        );
        verify(propertyRepository, times(1)).findById("INVALID");
    }

    @Test
    @DisplayName("Should throw exception when adding room type to inactive property")
    void testCreateNewRoomType_InactiveProperty() {
        // Arrange
        property.setActiveStatus(0);
        List<CreateRoomTypeRequestDTO> roomTypeRequests = new ArrayList<>();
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
        roomTypeReq2.setName("Deluxe");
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
        roomTypeReq.setName("Deluxe"); // Already exists in setUp
        roomTypeReq.setFloor(1);      // Already exists in setUp
        roomTypeRequests.add(roomTypeReq);

        when(propertyRepository.findById("APT-1234-001")).thenReturn(Optional.of(property));

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () ->
                propertyService.createNewRoomType("APT-1234-001", roomTypeRequests)
        );
        verify(propertyRepository, times(1)).findById("APT-1234-001");
    }


    // @Test
    // @DisplayName("Should create room maintenance successfully")
    // void testCreateRoomMaintenance_Success() {
    //     // Arrange
    //     maintenanceRequest = new CreateRoomMaintenanceRequestDTO();
    //     maintenanceRequest.setRoomID("APT-1234-001-101");
    //     maintenanceRequest.setMaintenanceStart(LocalDateTime.of(2025, 12, 5, 10, 0));
    //     maintenanceRequest.setMaintenanceEnd(LocalDateTime.of(2025, 12, 6, 10, 0));

    //     Room updatedRoom = room.toBuilder().availabilityStatus(0).build();

    //     when(roomRepository.findById("APT-1234-001-101")).thenReturn(Optional.of(room));
    //     when(roomRepository.countOverlappingBookingsForRoom(anyString(), any(), any())).thenReturn(0L);
    //     when(roomRepository.save(any(Room.class))).thenReturn(updatedRoom);

    //     // Act
    //     RoomResponseDTO result = propertyService.createRoomMaintenance(maintenanceRequest);

    //     // Assert
    //     assertNotNull(result);
    //     assertEquals(0, result.getAvailabilityStatus()); // Status set to unavailable
    //     verify(roomRepository, times(1)).findById("APT-1234-001-101");
    //     verify(roomRepository, times(1)).countOverlappingBookingsForRoom(anyString(), any(), any());
    //     verify(roomRepository, times(1)).save(any(Room.class));
    // }

    // @Test
    // @DisplayName("Should create room maintenance and replace future maintenance")
    // void testCreateRoomMaintenance_ReplaceFutureMaintenance() {
    //     // Arrange
    //     // Set an existing future maintenance
    //     room.setMaintenanceStart(LocalDateTime.now().plusDays(10));
    //     room.setMaintenanceEnd(LocalDateTime.now().plusDays(11));

    //     maintenanceRequest = new CreateRoomMaintenanceRequestDTO();
    //     maintenanceRequest.setRoomID("APT-1234-001-101");
    //     maintenanceRequest.setMaintenanceStart(LocalDateTime.of(2025, 12, 5, 10, 0));
    //     maintenanceRequest.setMaintenanceEnd(LocalDateTime.of(2025, 12, 6, 10, 0));

    //     Room updatedRoom = room.toBuilder()
    //         .maintenanceStart(maintenanceRequest.getMaintenanceStart())
    //         .maintenanceEnd(maintenanceRequest.getMaintenanceEnd())
    //         .availabilityStatus(0)
    //         .build();

    //     when(roomRepository.findById("APT-1234-001-101")).thenReturn(Optional.of(room));
    //     when(roomRepository.countOverlappingBookingsForRoom(anyString(), any(), any())).thenReturn(0L);
    //     when(roomRepository.save(any(Room.class))).thenReturn(updatedRoom);

    //     // Act
    //     RoomResponseDTO result = propertyService.createRoomMaintenance(maintenanceRequest);

    //     // Assert
    //     assertNotNull(result);
    //     assertEquals(0, result.getAvailabilityStatus());
    //     assertEquals(maintenanceRequest.getMaintenanceStart(), updatedRoom.getMaintenanceStart());
    //     verify(roomRepository, times(1)).findById("APT-1234-001-101");
    //     verify(roomRepository, times(1)).save(any(Room.class));
    // }


    @Test
    @DisplayName("Should throw exception when room not found for maintenance")
    void testCreateRoomMaintenance_RoomNotFound() {
        // Arrange
        maintenanceRequest.setRoomID("INVALID");
        when(roomRepository.findById("INVALID")).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () ->
                propertyService.createRoomMaintenance(maintenanceRequest)
        );
        verify(roomRepository, times(1)).findById("INVALID");
    }

    @Test
    @DisplayName("Should throw exception when room is inactive for maintenance")
    void testCreateRoomMaintenance_RoomInactive() {
        // Arrange
        room.setActiveRoom(0); // Set room to inactive
        maintenanceRequest.setRoomID("APT-1234-001-101");
        when(roomRepository.findById("APT-1234-001-101")).thenReturn(Optional.of(room));

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () ->
                propertyService.createRoomMaintenance(maintenanceRequest)
        );
        verify(roomRepository, times(1)).findById("APT-1234-001-101");
    }

    @Test
    @DisplayName("Should throw exception when maintenance end date is before start date")
    void testCreateRoomMaintenance_EndDateBeforeStartDate() {
        // Arrange
        maintenanceRequest.setRoomID("APT-1234-001-101");
        maintenanceRequest.setMaintenanceStart(LocalDateTime.of(2025, 12, 6, 10, 0));
        maintenanceRequest.setMaintenanceEnd(LocalDateTime.of(2025, 12, 5, 10, 0)); // End before start

        when(roomRepository.findById("APT-1234-001-101")).thenReturn(Optional.of(room));

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () ->
                propertyService.createRoomMaintenance(maintenanceRequest)
        );
        verify(roomRepository, times(1)).findById("APT-1234-001-101");
    }


    @Test
    @DisplayName("Should throw exception when maintenance period conflicts with bookings")
    void testCreateRoomMaintenance_ConflictingBooking() {
        // Arrange
        maintenanceRequest.setRoomID("APT-1234-001-101");
        maintenanceRequest.setMaintenanceStart(LocalDateTime.of(2025, 12, 5, 10, 0));
        maintenanceRequest.setMaintenanceEnd(LocalDateTime.of(2025, 12, 6, 10, 0));

        when(roomRepository.findById("APT-1234-001-101")).thenReturn(Optional.of(room));
        when(roomRepository.countOverlappingBookingsForRoom(anyString(), any(), any())).thenReturn(1L);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () ->
                propertyService.createRoomMaintenance(maintenanceRequest)
        );
        verify(roomRepository, times(1)).findById("APT-1234-001-101");
        verify(roomRepository, times(1)).countOverlappingBookingsForRoom(anyString(), any(), any());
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
}