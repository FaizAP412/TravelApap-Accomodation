package apap.ti._5.accomodation_2306221352_be.restcontroller;

import apap.ti._5.accomodation_2306221352_be.restdto.request.property.CreatePropertyRequestDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.request.property.UpdatePropertyRequestDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.request.room.CreateRoomMaintenanceRequestDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.request.roomtype.AddRoomTypeRequestDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.request.roomtype.CreateRoomTypeRequestDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.request.roomtype.UpdateRoomTypeRequestDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.response.property.PropertyResponseDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.response.room.RoomResponseDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.response.roomtype.RoomTypeResponseDTO;
import apap.ti._5.accomodation_2306221352_be.restservice.PropertyRestService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;

@SpringBootTest
@AutoConfigureMockMvc
@ExtendWith(MockitoExtension.class)
class PropertyRestControllerTest {

    private MockMvc mockMvc;

    @Mock
    private PropertyRestService propertyRestService;

    @InjectMocks
    private PropertyRestController controller;

    private PropertyResponseDTO propertyResponseDTO;
    private CreatePropertyRequestDTO createPropertyRequest;
    private UpdatePropertyRequestDTO updatePropertyRequest;
    private AddRoomTypeRequestDTO addRoomTypeRequest;
    private CreateRoomMaintenanceRequestDTO createRoomMaintenanceRequest;
    private UUID propertyOwnerId;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        propertyOwnerId = UUID.randomUUID();

        propertyResponseDTO = PropertyResponseDTO.builder()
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
                .ownerID(propertyOwnerId)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        createPropertyRequest = new CreatePropertyRequestDTO();
        createPropertyRequest.setPropertyName("Test Apartment");
        createPropertyRequest.setType(3);
        createPropertyRequest.setAddress("Jl. Test No. 123");
        createPropertyRequest.setProvince(31);
        createPropertyRequest.setDescription("Test property");
        createPropertyRequest.setOwnerName("Owner Name");
        createPropertyRequest.setOwnerID(propertyOwnerId);

        List<CreateRoomTypeRequestDTO> roomTypes = new ArrayList<>();
        CreateRoomTypeRequestDTO roomType = new CreateRoomTypeRequestDTO();
        roomType.setName("Deluxe");
        roomType.setPrice(500000);
        roomType.setCapacity(2);
        roomType.setFloor(1);
        roomType.setQuantityRooms(5);
        roomType.setDescription("Deluxe room");
        roomType.setFacility("AC, TV, WiFi");
        roomTypes.add(roomType);
        createPropertyRequest.setRoomTypes(roomTypes);

        updatePropertyRequest = new UpdatePropertyRequestDTO();
        updatePropertyRequest.setPropertyID(UUID.randomUUID());
        updatePropertyRequest.setPropertyName("Updated Apartment");
        updatePropertyRequest.setAddress("Jl. Updated");
        updatePropertyRequest.setDescription("Updated description");
        List<UpdateRoomTypeRequestDTO> updateRoomTypes = new ArrayList<>();
        UpdateRoomTypeRequestDTO updateRoomType = new UpdateRoomTypeRequestDTO();
        updateRoomType.setRoomTypeID(UUID.randomUUID());
        updateRoomType.setCapacity(1);
        updateRoomType.setPrice(300000);
        updateRoomType.setDescription("Standard room");
        updateRoomType.setFacility("AC, WiFi");
        updateRoomTypes.add(updateRoomType);
        updatePropertyRequest.setRoomTypes(updateRoomTypes);

        addRoomTypeRequest = new AddRoomTypeRequestDTO();
        addRoomTypeRequest.setPropertyID(UUID.randomUUID());
        List<CreateRoomTypeRequestDTO> newRoomTypes = new ArrayList<>();
        CreateRoomTypeRequestDTO newRoomType = new CreateRoomTypeRequestDTO();
        newRoomType.setName("Standard");
        newRoomType.setPrice(300000);
        newRoomType.setCapacity(1);
        newRoomType.setFloor(2);
        newRoomType.setQuantityRooms(3);
        newRoomType.setDescription("Standard room");
        newRoomType.setFacility("WiFi");
        newRoomTypes.add(newRoomType);
        addRoomTypeRequest.setRoomTypes(newRoomTypes);

        createRoomMaintenanceRequest = new CreateRoomMaintenanceRequestDTO();
        createRoomMaintenanceRequest.setRoomID(UUID.randomUUID());
        createRoomMaintenanceRequest.setMaintenanceStart(LocalDateTime.of(2025, 12, 5, 10, 0));
        createRoomMaintenanceRequest.setMaintenanceEnd(LocalDateTime.of(2025, 12, 6, 10, 0));
    }

    // ==================== GET ALL PROPERTIES TESTS ====================

    @Test
    @DisplayName("Should retrieve all properties successfully")
    void testGetAllProperties_Success() throws Exception {
        List<PropertyResponseDTO> properties = new ArrayList<>();
        properties.add(propertyResponseDTO);
        when(propertyRestService.getAllProperties()).thenReturn(properties);

        mockMvc.perform(get("/api/property"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Properties retrieved successfully"))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data[0].propertyID").exists());

        verify(propertyRestService, times(1)).getAllProperties();
    }

    @Test
    @DisplayName("Should retrieve all properties with filter successfully")
    void testGetAllPropertiesWithFilter_Success() throws Exception {
        List<PropertyResponseDTO> properties = new ArrayList<>();
        properties.add(propertyResponseDTO);
        when(propertyRestService.getAllPropertiesWithFilter("Test", 3, 1, "DESC"))
                .thenReturn(properties);

        mockMvc.perform(get("/api/property")
                .param("name", "Test")
                .param("type", "3")
                .param("status", "1")
                .param("sortBy", "DESC"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data[0].propertyName").value("Test Apartment"));

        verify(propertyRestService, times(1)).getAllPropertiesWithFilter("Test", 3, 1, "DESC");
    }

    @Test
    @DisplayName("Should retrieve all properties with filter name only")
    void testGetAllPropertiesWithFilter_NameOnly() throws Exception {
        List<PropertyResponseDTO> properties = List.of(propertyResponseDTO);
        when(propertyRestService.getAllPropertiesWithFilter("Test", null, null, "DESC"))
                .thenReturn(properties);

        mockMvc.perform(get("/api/property")
                .param("name", "Test"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(1)));

        verify(propertyRestService, times(1)).getAllPropertiesWithFilter("Test", null, null, "DESC");
    }

    @Test
    @DisplayName("Should retrieve all properties with filter type only")
    void testGetAllPropertiesWithFilter_TypeOnly() throws Exception {
        List<PropertyResponseDTO> properties = List.of(propertyResponseDTO);
        when(propertyRestService.getAllPropertiesWithFilter(null, 3, null, "DESC"))
                .thenReturn(properties);

        mockMvc.perform(get("/api/property")
                .param("type", "3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(1)));

        verify(propertyRestService, times(1)).getAllPropertiesWithFilter(null, 3, null, "DESC");
    }

    @Test
    @DisplayName("Should retrieve all properties with filter status only")
    void testGetAllPropertiesWithFilter_StatusOnly() throws Exception {
        List<PropertyResponseDTO> properties = List.of(propertyResponseDTO);
        when(propertyRestService.getAllPropertiesWithFilter(null, null, 1, "DESC"))
                .thenReturn(properties);

        mockMvc.perform(get("/api/property")
                .param("status", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(1)));

        verify(propertyRestService, times(1)).getAllPropertiesWithFilter(null, null, 1, "DESC");
    }

    @Test
    @DisplayName("Should retrieve properties with ASC sort")
    void testGetAllPropertiesWithFilter_SortAsc() throws Exception {
        List<PropertyResponseDTO> properties = List.of(propertyResponseDTO);
        when(propertyRestService.getAllPropertiesWithFilter("Test", null, null, "ASC"))
                .thenReturn(properties);

        mockMvc.perform(get("/api/property")
                .param("sortBy", "ASC")
                .param("name", "Test"))
                .andExpect(status().isOk());

        verify(propertyRestService, times(1)).getAllPropertiesWithFilter("Test", null, null, "ASC");
    }

    // ==================== CREATE PROPERTY TESTS ====================

    @Test
    @DisplayName("Should create property successfully")
    void testCreateProperty_Success() throws Exception {
        when(propertyRestService.createProperty(any())).thenReturn(propertyResponseDTO);

        mockMvc.perform(post("/api/property/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createPropertyRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value(201))
                .andExpect(jsonPath("$.message").value("Property created successfully"))
                .andExpect(jsonPath("$.data.propertyID").exists());

        verify(propertyRestService, times(1)).createProperty(any());
    }

    @Test
    @DisplayName("Should create property with timestamp")
    void testCreateProperty_WithTimestamp() throws Exception {
        when(propertyRestService.createProperty(any())).thenReturn(propertyResponseDTO);

        mockMvc.perform(post("/api/property/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createPropertyRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.timestamp").exists());

        verify(propertyRestService, times(1)).createProperty(any());
    }

    @Test
    @DisplayName("Should return bad request when creating property with validation error")
    void testCreateProperty_ValidationError() throws Exception {
        CreatePropertyRequestDTO invalidRequest = new CreatePropertyRequestDTO();

        mockMvc.perform(post("/api/property/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verify(propertyRestService, never()).createProperty(any());
    }

    @Test
    @DisplayName("Should return bad request when creating property with IllegalArgumentException")
    void testCreateProperty_IllegalArgumentException() throws Exception {
        when(propertyRestService.createProperty(any()))
                .thenThrow(new IllegalArgumentException("Invalid property data"));

        mockMvc.perform(post("/api/property/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createPropertyRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Invalid property data"));

        verify(propertyRestService, times(1)).createProperty(any());
    }

    @Test
    @DisplayName("Should handle exception when creating property")
    void testCreateProperty_Exception() throws Exception {
        when(propertyRestService.createProperty(any()))
                .thenThrow(new RuntimeException("Database error"));

        mockMvc.perform(post("/api/property/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createPropertyRequest)))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.message").value(containsString("Error creating property")));

        verify(propertyRestService, times(1)).createProperty(any());
    }

    // ==================== GET PROPERTY DETAIL TESTS ====================

    @Test
    @DisplayName("Should retrieve property detail successfully")
    void testGetPropertyDetail_Success() throws Exception {
        UUID testPropertyId = UUID.randomUUID();
        when(propertyRestService.getPropertyDetailByID(any(UUID.class),
                eq(LocalDate.of(2025, 12, 1)),
                eq(LocalDate.of(2025, 12, 2))))
                .thenReturn(propertyResponseDTO);

        mockMvc.perform(get("/api/property/" + testPropertyId)
                .param("checkInDate", "2025-12-01")
                .param("checkOutDate", "2025-12-02"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Property detail retrieved successfully"))
                .andExpect(jsonPath("$.data.propertyID").exists());

        verify(propertyRestService, times(1)).getPropertyDetailByID(any(UUID.class),
                eq(LocalDate.of(2025, 12, 1)),
                eq(LocalDate.of(2025, 12, 2)));
    }

    @Test
    @DisplayName("Should retrieve property detail with default dates when not provided")
    void testGetPropertyDetail_DefaultDates() throws Exception {
        UUID testPropertyId = UUID.randomUUID();
        when(propertyRestService.getPropertyDetailByID(any(UUID.class), any(), any()))
                .thenReturn(propertyResponseDTO);

        mockMvc.perform(get("/api/property/" + testPropertyId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200));

        verify(propertyRestService, times(1)).getPropertyDetailByID(any(UUID.class), any(), any());
    }

    @Test
    @DisplayName("Should retrieve property detail with only check-in date provided")
    void testGetPropertyDetail_OnlyCheckInDate() throws Exception {
        UUID testPropertyId = UUID.randomUUID();
        when(propertyRestService.getPropertyDetailByID(any(UUID.class), any(), any()))
                .thenReturn(propertyResponseDTO);

        mockMvc.perform(get("/api/property/" + testPropertyId)
                .param("checkInDate", "2025-12-01"))
                .andExpect(status().isOk());

        verify(propertyRestService, times(1)).getPropertyDetailByID(any(UUID.class), any(), any());
    }

    @Test
    @DisplayName("Should return not found when property detail returns null")
    void testGetPropertyDetail_ReturnsNull() throws Exception {
        UUID invalidId = UUID.randomUUID();
        when(propertyRestService.getPropertyDetailByID(any(UUID.class), any(), any()))
                .thenReturn(null);

        mockMvc.perform(get("/api/property/" + invalidId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Property not found"));

        verify(propertyRestService, times(1)).getPropertyDetailByID(any(UUID.class), any(), any());
    }

    @Test
    @DisplayName("Should return not found when property detail throws IllegalArgumentException")
    void testGetPropertyDetail_IllegalArgumentException() throws Exception {
        UUID invalidId = UUID.randomUUID();
        when(propertyRestService.getPropertyDetailByID(any(UUID.class), any(), any()))
                .thenThrow(new IllegalArgumentException("Property not found"));

        mockMvc.perform(get("/api/property/" + invalidId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Property not found"));

        verify(propertyRestService, times(1)).getPropertyDetailByID(any(UUID.class), any(), any());
    }

    @Test
    @DisplayName("Should handle exception when retrieving property detail")
    void testGetPropertyDetail_Exception() throws Exception {
        UUID testPropertyId = UUID.randomUUID();
        when(propertyRestService.getPropertyDetailByID(any(UUID.class), any(), any()))
                .thenThrow(new RuntimeException("Database error"));

        mockMvc.perform(get("/api/property/" + testPropertyId))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.message").value(containsString("Error retrieving property detail")));

        verify(propertyRestService, times(1)).getPropertyDetailByID(any(UUID.class), any(), any());
    }

    // ==================== UPDATE PROPERTY TESTS ====================

    @Test
    @DisplayName("Should update property successfully")
    void testUpdateProperty_Success() throws Exception {
        when(propertyRestService.updateProperty(any())).thenReturn(propertyResponseDTO);

        mockMvc.perform(put("/api/property/update")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updatePropertyRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Property updated successfully"))
                .andExpect(jsonPath("$.data.propertyID").exists());

        verify(propertyRestService, times(1)).updateProperty(any());
    }

    @Test
    @DisplayName("Should return bad request when updating property with validation error")
    void testUpdateProperty_ValidationError() throws Exception {
        UpdatePropertyRequestDTO invalidRequest = new UpdatePropertyRequestDTO();

        mockMvc.perform(put("/api/property/update")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verify(propertyRestService, never()).updateProperty(any());
    }

    @Test
    @DisplayName("Should return not found when updating non-existent property")
    void testUpdateProperty_NotFound() throws Exception {
        when(propertyRestService.updateProperty(any()))
                .thenThrow(new IllegalArgumentException("Property not found for update"));

        mockMvc.perform(put("/api/property/update")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updatePropertyRequest)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Property not found for update"));

        verify(propertyRestService, times(1)).updateProperty(any());
    }

    @Test
    @DisplayName("Should handle exception when updating property")
    void testUpdateProperty_Exception() throws Exception {
        when(propertyRestService.updateProperty(any()))
                .thenThrow(new RuntimeException("Database error"));

        mockMvc.perform(put("/api/property/update")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updatePropertyRequest)))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.message").value(containsString("Error updating property")));

        verify(propertyRestService, times(1)).updateProperty(any());
    }

    // ==================== GET PROPERTY FOR UPDATE TESTS ====================

    @Test
    @DisplayName("Should get property for update successfully")
    void testGetPropertyForUpdate_Success() throws Exception {
        UUID testPropertyId = UUID.randomUUID();
        when(propertyRestService.getPropertyByID(any(UUID.class)))
                .thenReturn(propertyResponseDTO);

        mockMvc.perform(get("/api/property/update/" + testPropertyId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Property retrieved successfully"));

        verify(propertyRestService, times(1)).getPropertyByID(any(UUID.class));
    }

    @Test
    @DisplayName("Should return not found when property for update not found")
    void testGetPropertyForUpdate_NotFound() throws Exception {
        UUID invalidId = UUID.randomUUID();
        when(propertyRestService.getPropertyByID(any(UUID.class))).thenReturn(null);

        mockMvc.perform(get("/api/property/update/" + invalidId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Property not found"));

        verify(propertyRestService, times(1)).getPropertyByID(any(UUID.class));
    }

    // ==================== DELETE PROPERTY TESTS ====================

    @Test
    @DisplayName("Should delete property successfully")
    void testDeleteProperty_Success() throws Exception {
        UUID testPropertyId = UUID.randomUUID();
        when(propertyRestService.deletePropertyByID(any(UUID.class))).thenReturn(true);

        mockMvc.perform(delete("/api/property/delete/" + testPropertyId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Property deleted successfully"))
                .andExpect(jsonPath("$.data").exists());

        verify(propertyRestService, times(1)).deletePropertyByID(any(UUID.class));
    }

    @Test
    @DisplayName("Should return bad request when deleting property fails")
    void testDeleteProperty_Failure() throws Exception {
        UUID testPropertyId = UUID.randomUUID();
        when(propertyRestService.deletePropertyByID(any(UUID.class))).thenReturn(false);

        mockMvc.perform(delete("/api/property/delete/" + testPropertyId))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value(containsString("cannot be deleted")));

        verify(propertyRestService, times(1)).deletePropertyByID(any(UUID.class));
    }

    @Test
    @DisplayName("Should handle exception when deleting property")
    void testDeleteProperty_Exception() throws Exception {
        UUID testPropertyId = UUID.randomUUID();
        when(propertyRestService.deletePropertyByID(any(UUID.class)))
                .thenThrow(new RuntimeException("Database error"));

        mockMvc.perform(delete("/api/property/delete/" + testPropertyId))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.message").value(containsString("Error deleting property")));

        verify(propertyRestService, times(1)).deletePropertyByID(any(UUID.class));
    }

    // ==================== ADD ROOM TYPE TESTS ====================

    @Test
    @DisplayName("Should add room type successfully")
    void testAddRoomType_Success() throws Exception {
        List<RoomTypeResponseDTO> responses = new ArrayList<>();
        RoomTypeResponseDTO roomTypeResponse = new RoomTypeResponseDTO();
        roomTypeResponse.setName("Standard");
        responses.add(roomTypeResponse);

        when(propertyRestService.createNewRoomType(any(UUID.class), anyList()))
                .thenReturn(responses);

        mockMvc.perform(post("/api/property/updateroom")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(addRoomTypeRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value(201))
                .andExpect(jsonPath("$.message").value("Room type(s) added successfully"))
                .andExpect(jsonPath("$.data", hasSize(1)));

        verify(propertyRestService, times(1)).createNewRoomType(any(UUID.class), anyList());
    }

    @Test
    @DisplayName("Should return bad request when adding room type with validation error")
    void testAddRoomType_ValidationError() throws Exception {
        AddRoomTypeRequestDTO invalidRequest = new AddRoomTypeRequestDTO();

        mockMvc.perform(post("/api/property/updateroom")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verify(propertyRestService, never()).createNewRoomType(any(UUID.class), anyList());
    }

    @Test
    @DisplayName("Should return conflict when adding duplicate room type")
    void testAddRoomType_Conflict() throws Exception {
        when(propertyRestService.createNewRoomType(any(UUID.class), anyList()))
                .thenThrow(new IllegalArgumentException("Room type already exists"));

        mockMvc.perform(post("/api/property/updateroom")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(addRoomTypeRequest)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message").value("Room type already exists"));

        verify(propertyRestService, times(1)).createNewRoomType(any(UUID.class), anyList());
    }

    @Test
    @DisplayName("Should handle exception when adding room type")
    void testAddRoomType_Exception() throws Exception {
        when(propertyRestService.createNewRoomType(any(UUID.class), anyList()))
                .thenThrow(new RuntimeException("Database error"));

        mockMvc.perform(post("/api/property/updateroom")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(addRoomTypeRequest)))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.message").value(containsString("Error adding room type")));

        verify(propertyRestService, times(1)).createNewRoomType(any(UUID.class), anyList());
    }

    // ==================== GET PROPERTY FOR ADD ROOM TYPE TESTS ====================

    @Test
    @DisplayName("Should get property for adding room type successfully")
    void testGetPropertyForAddRoomType_Success() throws Exception {
        UUID testPropertyId = UUID.randomUUID();
        when(propertyRestService.getPropertyByID(any(UUID.class)))
                .thenReturn(propertyResponseDTO);

        mockMvc.perform(get("/api/property/updateroom/" + testPropertyId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Property retrieved successfully"));

        verify(propertyRestService, times(1)).getPropertyByID(any(UUID.class));
    }

    @Test
    @DisplayName("Should return not found when property for adding room type not found")
    void testGetPropertyForAddRoomType_NotFound() throws Exception {
        UUID invalidId = UUID.randomUUID();
        when(propertyRestService.getPropertyByID(any(UUID.class))).thenReturn(null);

        mockMvc.perform(get("/api/property/updateroom/" + invalidId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Property not found"));

        verify(propertyRestService, times(1)).getPropertyByID(any(UUID.class));
    }

}