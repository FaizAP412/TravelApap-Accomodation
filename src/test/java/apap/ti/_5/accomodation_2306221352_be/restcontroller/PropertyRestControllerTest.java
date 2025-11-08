package apap.ti._5.accomodation_2306221352_be.restcontroller;

import apap.ti._5.accomodation_2306221352_be.restdto.request.property.CreatePropertyRequestDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.request.property.UpdatePropertyRequestDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.request.room.CreateRoomMaintenanceRequestDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.request.roomtype.AddRoomTypeRequestDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.request.roomtype.CreateRoomTypeRequestDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.response.property.PropertyResponseDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.response.room.RoomResponseDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.response.roomtype.RoomTypeResponseDTO;
import apap.ti._5.accomodation_2306221352_be.restservice.PropertyRestService;
import com.fasterxml.jackson.databind.ObjectMapper;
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

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;

@SpringBootTest
@AutoConfigureMockMvc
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
        objectMapper.findAndRegisterModules();
        propertyOwnerId = UUID.randomUUID();

        propertyResponseDTO = PropertyResponseDTO.builder()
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
        roomType.setPrice((int) 500000L);
        roomType.setCapacity(2);
        roomType.setFloor(1);
        roomType.setQuantityRooms(5);
        roomType.setDescription("Deluxe room");
        roomType.setFacility("AC, TV, WiFi");
        roomTypes.add(roomType);
        createPropertyRequest.setRoomTypes(roomTypes);

        updatePropertyRequest = new UpdatePropertyRequestDTO();
        updatePropertyRequest.setPropertyID("APT-1234-001");
        updatePropertyRequest.setPropertyName("Updated Apartment");
        updatePropertyRequest.setAddress("Jl. Updated");
        updatePropertyRequest.setDescription("Updated description");
        updatePropertyRequest.setRoomTypes(new ArrayList<>());

        addRoomTypeRequest = new AddRoomTypeRequestDTO();
        addRoomTypeRequest.setPropertyID("APT-1234-001");
        List<CreateRoomTypeRequestDTO> newRoomTypes = new ArrayList<>();
        CreateRoomTypeRequestDTO newRoomType = new CreateRoomTypeRequestDTO();
        newRoomType.setName("Standard");
        newRoomType.setPrice((int) 300000L);
        newRoomType.setCapacity(1);
        newRoomType.setFloor(2);
        newRoomType.setQuantityRooms(3);
        newRoomTypes.add(newRoomType);
        addRoomTypeRequest.setRoomTypes(newRoomTypes);

        createRoomMaintenanceRequest = new CreateRoomMaintenanceRequestDTO();
        createRoomMaintenanceRequest.setRoomID("APT-1234-001-101");
        createRoomMaintenanceRequest.setMaintenanceStart(LocalDateTime.of(2025, 12, 5, 10, 0));
        createRoomMaintenanceRequest.setMaintenanceEnd(LocalDateTime.of(2025, 12, 6, 10, 0));
    }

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
                .andExpect(jsonPath("$.data[0].propertyID").value("APT-1234-001"));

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

    // @Test
    // @DisplayName("Should retrieve all properties with filter using ASC sort")
    // void testGetAllPropertiesWithFilter_SortAsc() throws Exception {
    //     List<PropertyResponseDTO> properties = List.of(propertyResponseDTO);
    //     when(propertyRestService.getAllPropertiesWithFilter(null, null, null, "ASC"))
    //             .thenReturn(properties);

    //     mockMvc.perform(get("/api/property")
    //             .param("sortBy", "ASC"))
    //             .andExpect(status().isOk());

    //     verify(propertyRestService, times(1)).getAllPropertiesWithFilter(null, null, null, "ASC");
    // }

    // @Test
    // @DisplayName("Should handle exception when retrieving all properties")
    // void testGetAllProperties_Exception() throws Exception {
    //     when(propertyRestService.getAllProperties())
    //             .thenThrow(new RuntimeException("Database error"));

    //     mockMvc.perform(get("/api/property"))
    //             .andExpect(status().isInternalServerError())
    //             .andExpect(jsonPath("$.status").value(500))
    //             .andExpect(jsonPath("$.message").value(containsString("Database error")));

    //     verify(propertyRestService, times(1)).getAllProperties();
    // }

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
                .andExpect(jsonPath("$.data.propertyID").value("APT-1234-001"));

        verify(propertyRestService, times(1)).createProperty(any());
    }

    @Test
    @DisplayName("Should create property with timestamp")
    void testCreateProperty_WithTimestamp() throws Exception {
        PropertyResponseDTO response = PropertyResponseDTO.builder()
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
                .ownerID(propertyOwnerId)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(propertyRestService.createProperty(any())).thenReturn(response);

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

    @Test
    @DisplayName("Should retrieve property detail successfully")
    void testGetPropertyDetail_Success() throws Exception {
        when(propertyRestService.getPropertyDetailByID("APT-1234-001",
                LocalDate.of(2025, 12, 1),
                LocalDate.of(2025, 12, 2)))
                .thenReturn(propertyResponseDTO);

        mockMvc.perform(get("/api/property/APT-1234-001")
                .param("checkInDate", "2025-12-01")
                .param("checkOutDate", "2025-12-02"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Property detail retrieved successfully"))
                .andExpect(jsonPath("$.data.propertyID").value("APT-1234-001"));

        verify(propertyRestService, times(1)).getPropertyDetailByID("APT-1234-001",
                LocalDate.of(2025, 12, 1),
                LocalDate.of(2025, 12, 2));
    }

    @Test
    @DisplayName("Should retrieve property detail with default dates when not provided")
    void testGetPropertyDetail_DefaultDates() throws Exception {
        when(propertyRestService.getPropertyDetailByID(eq("APT-1234-001"), any(), any()))
                .thenReturn(propertyResponseDTO);

        mockMvc.perform(get("/api/property/APT-1234-001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200));

        verify(propertyRestService, times(1)).getPropertyDetailByID(eq("APT-1234-001"), any(), any());
    }

    @Test
    @DisplayName("Should retrieve property detail with only check-in date provided")
    void testGetPropertyDetail_OnlyCheckInDate() throws Exception {
        when(propertyRestService.getPropertyDetailByID(eq("APT-1234-001"), any(), any()))
                .thenReturn(propertyResponseDTO);

        mockMvc.perform(get("/api/property/APT-1234-001")
                .param("checkInDate", "2025-12-01"))
                .andExpect(status().isOk());

        verify(propertyRestService, times(1)).getPropertyDetailByID(eq("APT-1234-001"), any(), any());
    }

    @Test
    @DisplayName("Should return not found when property detail not found")
    void testGetPropertyDetail_NotFound() throws Exception {
        when(propertyRestService.getPropertyDetailByID(anyString(), any(), any()))
                .thenThrow(new IllegalArgumentException("Property not found"));

        mockMvc.perform(get("/api/property/INVALID"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Property not found"));

        verify(propertyRestService, times(1)).getPropertyDetailByID(anyString(), any(), any());
    }

    @Test
    @DisplayName("Should handle exception when retrieving property detail")
    void testGetPropertyDetail_Exception() throws Exception {
        when(propertyRestService.getPropertyDetailByID(anyString(), any(), any()))
                .thenThrow(new RuntimeException("Database error"));

        mockMvc.perform(get("/api/property/APT-1234-001"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.message").value(containsString("Error retrieving property detail")));

        verify(propertyRestService, times(1)).getPropertyDetailByID(anyString(), any(), any());
    }

    // @Test
    // @DisplayName("Should update property successfully")
    // void testUpdateProperty_Success() throws Exception {
    //     when(propertyRestService.updateProperty(any())).thenReturn(propertyResponseDTO);

    //     mockMvc.perform(put("/api/property/update")
    //             .contentType(MediaType.APPLICATION_JSON)
    //             .content(objectMapper.writeValueAsString(updatePropertyRequest)))
    //             .andExpect(status().isOk())
    //             .andExpect(jsonPath("$.status").value(200))
    //             .andExpect(jsonPath("$.message").value("Property updated successfully"))
    //             .andExpect(jsonPath("$.data.propertyID").value("APT-1234-001"));

    //     verify(propertyRestService, times(1)).updateProperty(any());
    // }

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

    // @Test
    // @DisplayName("Should return not found when updating non-existent property")
    // void testUpdateProperty_NotFound() throws Exception {
    //     when(propertyRestService.updateProperty(any()))
    //             .thenThrow(new IllegalArgumentException("Property not found for update"));

    //     mockMvc.perform(put("/api/property/update")
    //             .contentType(MediaType.APPLICATION_JSON)
    //             .content(objectMapper.writeValueAsString(updatePropertyRequest)))
    //             .andExpect(status().isNotFound())
    //             .andExpect(jsonPath("$.status").value(404))
    //             .andExpect(jsonPath("$.message").value("Property not found for update"));

    //     verify(propertyRestService, times(1)).updateProperty(any());
    // }

    // @Test
    // @DisplayName("Should handle exception when updating property")
    // void testUpdateProperty_Exception() throws Exception {
    //     when(propertyRestService.updateProperty(any()))
    //             .thenThrow(new RuntimeException("Database error"));

    //     mockMvc.perform(put("/api/property/update")
    //             .contentType(MediaType.APPLICATION_JSON)
    //             .content(objectMapper.writeValueAsString(updatePropertyRequest)))
    //             .andExpect(status().isInternalServerError())
    //             .andExpect(jsonPath("$.status").value(500))
    //             .andExpect(jsonPath("$.message").value(containsString("Error updating property")));

    //     verify(propertyRestService, times(1)).updateProperty(any());
    // }

    @Test
    @DisplayName("Should get property for update successfully")
    void testGetPropertyForUpdate_Success() throws Exception {
        when(propertyRestService.getPropertyByID("APT-1234-001"))
                .thenReturn(propertyResponseDTO);

        mockMvc.perform(get("/api/property/update/APT-1234-001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Property retrieved successfully"));

        verify(propertyRestService, times(1)).getPropertyByID("APT-1234-001");
    }

    @Test
    @DisplayName("Should return not found when property for update not found")
    void testGetPropertyForUpdate_NotFound() throws Exception {
        when(propertyRestService.getPropertyByID("INVALID")).thenReturn(null);

        mockMvc.perform(get("/api/property/update/INVALID"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Property not found"));

        verify(propertyRestService, times(1)).getPropertyByID("INVALID");
    }

    @Test
    @DisplayName("Should delete property successfully")
    void testDeleteProperty_Success() throws Exception {
        when(propertyRestService.deletePropertyByID("APT-1234-001")).thenReturn(true);

        mockMvc.perform(delete("/api/property/delete/APT-1234-001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Property deleted successfully"))
                .andExpect(jsonPath("$.data").value("APT-1234-001"));

        verify(propertyRestService, times(1)).deletePropertyByID("APT-1234-001");
    }

    @Test
    @DisplayName("Should return bad request when deleting property fails")
    void testDeleteProperty_Failure() throws Exception {
        when(propertyRestService.deletePropertyByID("APT-1234-001")).thenReturn(false);

        mockMvc.perform(delete("/api/property/delete/APT-1234-001"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value(containsString("cannot be deleted")));

        verify(propertyRestService, times(1)).deletePropertyByID("APT-1234-001");
    }

    @Test
    @DisplayName("Should handle exception when deleting property")
    void testDeleteProperty_Exception() throws Exception {
        when(propertyRestService.deletePropertyByID("APT-1234-001"))
                .thenThrow(new RuntimeException("Database error"));

        mockMvc.perform(delete("/api/property/delete/APT-1234-001"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.message").value(containsString("Error deleting property")));

        verify(propertyRestService, times(1)).deletePropertyByID("APT-1234-001");
    }

    // @Test
    // @DisplayName("Should add room type successfully")
    // void testAddRoomType_Success() throws Exception {
    //     List<RoomTypeResponseDTO> responses = new ArrayList<>();
    //     RoomTypeResponseDTO roomTypeResponse = new RoomTypeResponseDTO();
    //     roomTypeResponse.setName("Standard");
    //     responses.add(roomTypeResponse);

    //     when(propertyRestService.createNewRoomType("APT-1234-001", addRoomTypeRequest.getRoomTypes()))
    //             .thenReturn(responses);

    //     mockMvc.perform(post("/api/property/updateroom")
    //             .contentType(MediaType.APPLICATION_JSON)
    //             .content(objectMapper.writeValueAsString(addRoomTypeRequest)))
    //             .andExpect(status().isCreated())
    //             .andExpect(jsonPath("$.status").value(201))
    //             .andExpect(jsonPath("$.message").value("Room type(s) added successfully"))
    //             .andExpect(jsonPath("$.data", hasSize(1)));

    //     verify(propertyRestService, times(1)).createNewRoomType(anyString(), anyList());
    // }

    @Test
    @DisplayName("Should return bad request when adding room type with validation error")
    void testAddRoomType_ValidationError() throws Exception {
        AddRoomTypeRequestDTO invalidRequest = new AddRoomTypeRequestDTO();

        mockMvc.perform(post("/api/property/updateroom")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verify(propertyRestService, never()).createNewRoomType(anyString(), anyList());
    }

    // @Test
    // @DisplayName("Should add room type successfully")
    // void testAddRoomType_Success() throws Exception {
    //     List<RoomTypeResponseDTO> responses = new ArrayList<>();
    //     RoomTypeResponseDTO roomTypeResponse = new RoomTypeResponseDTO();
    //     roomTypeResponse.setName("Standard");
    //     responses.add(roomTypeResponse);

    //     when(propertyRestService.createNewRoomType("APT-1234-001", addRoomTypeRequest.getRoomTypes()))
    //             .thenReturn(responses);

    //     mockMvc.perform(post("/api/property/updateroom")
    //             .contentType(MediaType.APPLICATION_JSON)
    //             .content(objectMapper.writeValueAsString(addRoomTypeRequest)))
    //             .andExpect(status().isCreated())
    //             .andExpect(jsonPath("$.status").value(201))
    //             .andExpect(jsonPath("$.message").value("Room type(s) added successfully"))
    //             .andExpect(jsonPath("$.data", hasSize(1)));

    //     verify(propertyRestService, times(1)).createNewRoomType("APT-1234-001", addRoomTypeRequest.getRoomTypes());
    // }

    @Test
    @DisplayName("Should return bad request when adding room type with complete room type data but missing required fields")
    void testAddRoomType_MissingRequiredFields() throws Exception {
        AddRoomTypeRequestDTO requestWithMissingFields = new AddRoomTypeRequestDTO();
        requestWithMissingFields.setPropertyID("APT-1234-001");
        List<CreateRoomTypeRequestDTO> roomTypes = new ArrayList<>();
        CreateRoomTypeRequestDTO roomType = new CreateRoomTypeRequestDTO();
        roomType.setName("Standard");
        roomType.setPrice(300000);
        roomType.setCapacity(1);
        roomType.setFloor(2);
        roomType.setQuantityRooms(3);
        roomTypes.add(roomType);
        requestWithMissingFields.setRoomTypes(roomTypes);

        mockMvc.perform(post("/api/property/updateroom")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestWithMissingFields)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verify(propertyRestService, never()).createNewRoomType(anyString(), anyList());
    }

    @Test
    @DisplayName("Should get property for adding room type successfully")
    void testGetPropertyForAddRoomType_Success() throws Exception {
        when(propertyRestService.getPropertyByID("APT-1234-001"))
                .thenReturn(propertyResponseDTO);

        mockMvc.perform(get("/api/property/updateroom/APT-1234-001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Property retrieved successfully"));

        verify(propertyRestService, times(1)).getPropertyByID("APT-1234-001");
    }

    @Test
    @DisplayName("Should return not found when property for adding room type not found")
    void testGetPropertyForAddRoomType_NotFound() throws Exception {
        when(propertyRestService.getPropertyByID("INVALID")).thenReturn(null);

        mockMvc.perform(get("/api/property/updateroom/INVALID"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Property not found"));

        verify(propertyRestService, times(1)).getPropertyByID("INVALID");
    }

    @Test
    @DisplayName("Should return bad request when property is inactive for adding room type")
    void testGetPropertyForAddRoomType_InactiveProperty() throws Exception {
        PropertyResponseDTO inactiveProperty = PropertyResponseDTO.builder()
                .propertyID("APT-1234-001")
                .propertyName("Inactive Property")
                .activeStatus(0)
                .build();

        when(propertyRestService.getPropertyByID("APT-1234-001"))
                .thenReturn(inactiveProperty);

        mockMvc.perform(get("/api/property/updateroom/APT-1234-001"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value(containsString("inactive")));

        verify(propertyRestService, times(1)).getPropertyByID("APT-1234-001");
    }

    @Test
    @DisplayName("Should handle exception when getting property for adding room type")
    void testGetPropertyForAddRoomType_Exception() throws Exception {
        when(propertyRestService.getPropertyByID("APT-1234-001"))
                .thenThrow(new RuntimeException("Database error"));

        mockMvc.perform(get("/api/property/updateroom/APT-1234-001"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.message").value(containsString("Error retrieving property")));

        verify(propertyRestService, times(1)).getPropertyByID("APT-1234-001");
    }

    @Test
    @DisplayName("Should create room maintenance successfully")
    void testCreateRoomMaintenance_Success() throws Exception {
        RoomResponseDTO roomResponse = new RoomResponseDTO();
        roomResponse.setRoomID("APT-1234-001-101");

        when(propertyRestService.createRoomMaintenance(any())).thenReturn(roomResponse);

        mockMvc.perform(post("/api/property/maintenance/add")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createRoomMaintenanceRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value(201))
                .andExpect(jsonPath("$.message").value("Room maintenance scheduled successfully"))
                .andExpect(jsonPath("$.data.roomID").value("APT-1234-001-101"));

        verify(propertyRestService, times(1)).createRoomMaintenance(any());
    }

    @Test
    @DisplayName("Should return bad request when creating room maintenance with validation error")
    void testCreateRoomMaintenance_ValidationError() throws Exception {
        CreateRoomMaintenanceRequestDTO invalidRequest = new CreateRoomMaintenanceRequestDTO();

        mockMvc.perform(post("/api/property/maintenance/add")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verify(propertyRestService, never()).createRoomMaintenance(any());
    }

    @Test
    @DisplayName("Should return bad request when creating room maintenance with invalid room")
    void testCreateRoomMaintenance_InvalidRoom() throws Exception {
        when(propertyRestService.createRoomMaintenance(any()))
                .thenThrow(new IllegalArgumentException("Room not found"));

        mockMvc.perform(post("/api/property/maintenance/add")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createRoomMaintenanceRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Room not found"));

        verify(propertyRestService, times(1)).createRoomMaintenance(any());
    }

    @Test
    @DisplayName("Should handle exception when creating room maintenance")
    void testCreateRoomMaintenance_Exception() throws Exception {
        when(propertyRestService.createRoomMaintenance(any()))
                .thenThrow(new RuntimeException("Database error"));
        mockMvc.perform(post("/api/property/maintenance/add")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createRoomMaintenanceRequest)))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.message").value(containsString("Error scheduling room maintenance")));

        verify(propertyRestService, times(1)).createRoomMaintenance(any());
    }
}