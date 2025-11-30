package apap.ti._5.accomodation_2306221352_be.restcontroller;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.*;

import apap.ti._5.accomodation_2306221352_be.restdto.external.UserProfileDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.request.property.CreatePropertyRequestDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.request.property.UpdatePropertyRequestDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.request.room.CreateRoomMaintenanceRequestDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.request.roomtype.AddRoomTypeRequestDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.response.BaseResponseDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.response.property.PropertyResponseDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.response.room.RoomResponseDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.response.roomtype.RoomTypeResponseDTO;
import apap.ti._5.accomodation_2306221352_be.restservice.PropertyRestService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

/**
 * REST Controller for managing accommodation properties.
 * <p>
 * Provides endpoints for CRUD operations on properties, room types,
 * and room maintenance scheduling. Includes filtering and availability
 * checking capabilities.
 * </p>
 * 
 * <h2>Authentication:</h2>
 * <p>All endpoints require JWT authentication. Some endpoints require
 * specific roles (SUPERADMIN or ACCOMMODATION_OWNER).</p>
 * 
 * <h2>Base URL:</h2>
 * <p>/api/property</p>
 * 
 * @author APAP Team 5
 * @version 1.0.0
 * @see PropertyRestService
 */
@RestController
@RequestMapping("/api")
@Tag(name = "Property", description = "Property management APIs for accommodations")
public class PropertyRestController {
    @Autowired
    private PropertyRestService propertyRestService;

    /** Base path for property endpoints */
    public static final String BASE_URL = "/property";
    /** Path for viewing property detail */
    public static final String VIEW_PROPERTY = BASE_URL + "/{id}";
    /** Path for creating new property */
    public static final String CREATE_PROPERTY = BASE_URL + "/create";
    /** Path for getting property data for update */
    public static final String GET_UPDATE_PROPERTY = BASE_URL + "/update/{id}";
    /** Path for updating property */
    public static final String UPDATE_PROPERTY = BASE_URL + "/update";
    /** Path for deleting property */
    public static final String DELETE_PROPERTY = BASE_URL + "/delete/{id}";
    /** Path for getting property data for room update */
    public static final String GET_UPDATE_ROOM = BASE_URL + "/updateroom/{id}";
    /** Path for adding room types */
    public static final String UPDATE_ROOM = BASE_URL + "/updateroom";
    /** Path for scheduling room maintenance */
    public static final String ADD_MAINTENANCE = BASE_URL + "/maintenance/add";
    /** Path for checking user profile */
    public static final String CHECK_USER_PROFILE = BASE_URL + "/user";

    @Operation(summary = "Get all properties", description = "Retrieve list of all properties with optional filters")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Properties retrieved successfully"),
        @ApiResponse(responseCode = "401", description = "Unauthorized - JWT token required")
    })
    @GetMapping(BASE_URL)
    public ResponseEntity<BaseResponseDTO<List<PropertyResponseDTO>>> getAllProperties(
            @Parameter(description = "Filter by property name") @RequestParam(required = false) String name,
            @Parameter(description = "Filter by property type (0: Hotel, 1: Villa, 2: Apartment)") @RequestParam(required = false) Integer type,
            @Parameter(description = "Filter by status (0: Inactive, 1: Active)") @RequestParam(required = false) Integer status,
            @Parameter(description = "Sort order (ASC or DESC)") @RequestParam(required = false, defaultValue = "DESC") String sortBy) {
        
        var baseResponseDTO = new BaseResponseDTO<List<PropertyResponseDTO>>();

        List<PropertyResponseDTO> properties;
        if (name != null || type != null || status != null) {
            properties = propertyRestService.getAllPropertiesWithFilter(name, type, status, sortBy);
        } else {
            properties = propertyRestService.getAllProperties();
        }

        baseResponseDTO.setStatus(HttpStatus.OK.value());
        baseResponseDTO.setMessage("Properties retrieved successfully");
        baseResponseDTO.setTimestamp(new Date());
        baseResponseDTO.setData(properties);
        
        return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
    }

    @Operation(summary = "Get user profile", description = "Retrieve current user's profile from external service")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "User profile retrieved successfully"),
        @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @GetMapping(CHECK_USER_PROFILE)
    public ResponseEntity<BaseResponseDTO<UserProfileDTO>> checkUserProfile() {
        var baseResponseDTO = new BaseResponseDTO<UserProfileDTO>();

        UserProfileDTO userProfile = propertyRestService.getUserProfile();

        baseResponseDTO.setStatus(HttpStatus.OK.value());
        baseResponseDTO.setMessage("User profile retrieved successfully");
        baseResponseDTO.setTimestamp(new Date());
        baseResponseDTO.setData(userProfile);

        return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
    }

    @Operation(summary = "Create new property", description = "Create a new accommodation property")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Property created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid request data"),
        @ApiResponse(responseCode = "401", description = "Unauthorized"),
        @ApiResponse(responseCode = "403", description = "Forbidden - requires Superadmin or Accommodation Owner role")
    })
    @PostMapping(BASE_URL + "/create")
    public ResponseEntity<BaseResponseDTO<PropertyResponseDTO>> createProperty(
            @Valid @RequestBody CreatePropertyRequestDTO createPropertyRequestDTO,
            BindingResult bindingResult) {
        
        var baseResponseDTO = new BaseResponseDTO<PropertyResponseDTO>();

        if (bindingResult.hasFieldErrors()) {
            StringBuilder errorMessages = new StringBuilder();
            bindingResult.getFieldErrors().forEach(error -> 
                errorMessages.append(error.getField()).append(": ").append(error.getDefaultMessage()).append("; ")
            );

            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(errorMessages.toString());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }

        try {
            PropertyResponseDTO result = propertyRestService.createProperty(createPropertyRequestDTO);
            baseResponseDTO.setStatus(HttpStatus.CREATED.value());
            baseResponseDTO.setMessage("Property created successfully");
            baseResponseDTO.setTimestamp(new Date());
            baseResponseDTO.setData(result);
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            baseResponseDTO.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            baseResponseDTO.setMessage("Error creating property: " + e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Operation(summary = "Get property detail", description = "Retrieve detailed information of a property including room availability")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Property detail retrieved successfully"),
        @ApiResponse(responseCode = "404", description = "Property not found"),
        @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @GetMapping(VIEW_PROPERTY)
    public ResponseEntity<BaseResponseDTO<PropertyResponseDTO>> getPropertyDetail(
            @Parameter(description = "Property ID") @PathVariable UUID id,
            @Parameter(description = "Check-in date for availability") @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkInDate,
            @Parameter(description = "Check-out date for availability") @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkOutDate) {

        var baseResponseDTO = new BaseResponseDTO<PropertyResponseDTO>();

        try {
            if (checkInDate == null || checkOutDate == null) {
                checkInDate = LocalDate.now();
                checkOutDate = LocalDate.now().plusDays(1);
            }

            PropertyResponseDTO property = propertyRestService.getPropertyDetailByID(id, checkInDate, checkOutDate);

            if (property == null) {
                baseResponseDTO.setStatus(HttpStatus.NOT_FOUND.value());
                baseResponseDTO.setMessage("Property not found");
                baseResponseDTO.setTimestamp(new Date());
                return new ResponseEntity<>(baseResponseDTO, HttpStatus.NOT_FOUND);
            }

            baseResponseDTO.setStatus(HttpStatus.OK.value());
            baseResponseDTO.setMessage("Property detail retrieved successfully");
            baseResponseDTO.setTimestamp(new Date());
            baseResponseDTO.setData(property);
            
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            baseResponseDTO.setStatus(HttpStatus.NOT_FOUND.value());
            baseResponseDTO.setMessage(e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            baseResponseDTO.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            baseResponseDTO.setMessage("Error retrieving property detail: " + e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Operation(summary = "Update property", description = "Update an existing property")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Property updated successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid request data"),
        @ApiResponse(responseCode = "404", description = "Property not found"),
        @ApiResponse(responseCode = "401", description = "Unauthorized"),
        @ApiResponse(responseCode = "403", description = "Forbidden - requires Superadmin or Accommodation Owner role")
    })
    @PutMapping(UPDATE_PROPERTY)
    public ResponseEntity<BaseResponseDTO<PropertyResponseDTO>> updateProperty(
            @Valid @RequestBody UpdatePropertyRequestDTO updatePropertyRequestDTO,
            BindingResult bindingResult) {
        
        var baseResponseDTO = new BaseResponseDTO<PropertyResponseDTO>();

        if (bindingResult.hasFieldErrors()) {
            StringBuilder errorMessages = new StringBuilder();
            bindingResult.getFieldErrors().forEach(error -> 
                errorMessages.append(error.getField()).append(": ").append(error.getDefaultMessage()).append("; ")
            );

            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(errorMessages.toString());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }

        try {
            PropertyResponseDTO result = propertyRestService.updateProperty(updatePropertyRequestDTO);
            baseResponseDTO.setStatus(HttpStatus.OK.value());
            baseResponseDTO.setMessage("Property updated successfully");
            baseResponseDTO.setTimestamp(new Date());
            baseResponseDTO.setData(result);
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            baseResponseDTO.setStatus(HttpStatus.NOT_FOUND.value());
            baseResponseDTO.setMessage(e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            baseResponseDTO.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            baseResponseDTO.setMessage("Error updating property: " + e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Operation(summary = "Get property for update", description = "Retrieve property data for update form")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Property retrieved successfully"),
        @ApiResponse(responseCode = "404", description = "Property not found"),
        @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @GetMapping(GET_UPDATE_PROPERTY)
    public ResponseEntity<BaseResponseDTO<PropertyResponseDTO>> getPropertyForUpdate(
            @Parameter(description = "Property ID") @PathVariable UUID id) {
        var baseResponseDTO = new BaseResponseDTO<PropertyResponseDTO>();

        PropertyResponseDTO property = propertyRestService.getPropertyByID(id);

        if (property == null) {
            baseResponseDTO.setStatus(HttpStatus.NOT_FOUND.value());
            baseResponseDTO.setMessage("Property not found");
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.NOT_FOUND);
        }

        baseResponseDTO.setStatus(HttpStatus.OK.value());
        baseResponseDTO.setMessage("Property retrieved successfully");
        baseResponseDTO.setTimestamp(new Date());
        baseResponseDTO.setData(property);
        
        return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
    }

    @Operation(summary = "Delete property", description = "Delete a property (soft delete)")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Property deleted successfully"),
        @ApiResponse(responseCode = "400", description = "Property cannot be deleted (has active bookings)"),
        @ApiResponse(responseCode = "401", description = "Unauthorized"),
        @ApiResponse(responseCode = "403", description = "Forbidden - requires Superadmin or Accommodation Owner role")
    })
    @DeleteMapping(DELETE_PROPERTY)
    public ResponseEntity<BaseResponseDTO<String>> deleteProperty(
            @Parameter(description = "Property ID") @PathVariable UUID id) {
        var baseResponseDTO = new BaseResponseDTO<String>();

        try {
            boolean deleted = propertyRestService.deletePropertyByID(id);
            if (!deleted) {
                baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
                baseResponseDTO.setMessage("Property cannot be deleted. It may not exist or has active bookings.");
                baseResponseDTO.setTimestamp(new Date());
                return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
            }

            baseResponseDTO.setStatus(HttpStatus.OK.value());
            baseResponseDTO.setMessage("Property deleted successfully");
            baseResponseDTO.setTimestamp(new Date());
            baseResponseDTO.setData(id.toString());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
        } catch (Exception e) {
            baseResponseDTO.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            baseResponseDTO.setMessage("Error deleting property: " + e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Operation(summary = "Add room type", description = "Add new room type(s) to a property")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Room type(s) added successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid request data"),
        @ApiResponse(responseCode = "409", description = "Room type already exists"),
        @ApiResponse(responseCode = "401", description = "Unauthorized"),
        @ApiResponse(responseCode = "403", description = "Forbidden - requires Superadmin or Accommodation Owner role")
    })
    @PostMapping(UPDATE_ROOM)
    public ResponseEntity<BaseResponseDTO<List<RoomTypeResponseDTO>>> addRoomType(
            @Valid @RequestBody AddRoomTypeRequestDTO addRoomTypeRequestDTO,
            BindingResult bindingResult) {
        var baseResponseDTO = new BaseResponseDTO<List<RoomTypeResponseDTO>>();

        if (bindingResult.hasErrors()) {
            StringBuilder errorMessages = new StringBuilder();
            bindingResult.getAllErrors().forEach(error -> 
                errorMessages.append(error.getDefaultMessage()).append("; ")
            );

            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(errorMessages.toString());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }

        try {
            List<RoomTypeResponseDTO> result = propertyRestService.createNewRoomType(
                addRoomTypeRequestDTO.getPropertyID(),
                addRoomTypeRequestDTO.getRoomTypes()
            );

            baseResponseDTO.setStatus(HttpStatus.CREATED.value());
            baseResponseDTO.setMessage("Room type(s) added successfully");
            baseResponseDTO.setTimestamp(new Date());
            baseResponseDTO.setData(result);
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            baseResponseDTO.setStatus(HttpStatus.CONFLICT.value());
            baseResponseDTO.setMessage(e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.CONFLICT);
        } catch (Exception e) {
            baseResponseDTO.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            baseResponseDTO.setMessage("Error adding room type: " + e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Operation(summary = "Get property for add room type", description = "Retrieve property data for adding room types")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Property retrieved successfully"),
        @ApiResponse(responseCode = "400", description = "Cannot add room type to inactive property"),
        @ApiResponse(responseCode = "404", description = "Property not found"),
        @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @GetMapping(GET_UPDATE_ROOM)
    public ResponseEntity<BaseResponseDTO<PropertyResponseDTO>> getPropertyForAddRoomType(
            @Parameter(description = "Property ID") @PathVariable UUID id) {
        var baseResponseDTO = new BaseResponseDTO<PropertyResponseDTO>();

        try {
            PropertyResponseDTO property = propertyRestService.getPropertyByID(id);

            if (property == null) {
                baseResponseDTO.setStatus(HttpStatus.NOT_FOUND.value());
                baseResponseDTO.setMessage("Property not found");
                baseResponseDTO.setTimestamp(new Date());
                return new ResponseEntity<>(baseResponseDTO, HttpStatus.NOT_FOUND);
            }

            if (property.getActiveStatus() == 0) {
                baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
                baseResponseDTO.setMessage("Cannot add room type to inactive property");
                baseResponseDTO.setTimestamp(new Date());
                return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
            }

            baseResponseDTO.setStatus(HttpStatus.OK.value());
            baseResponseDTO.setMessage("Property retrieved successfully");
            baseResponseDTO.setTimestamp(new Date());
            baseResponseDTO.setData(property);
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
        } catch (Exception e) {
            baseResponseDTO.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            baseResponseDTO.setMessage("Error retrieving property: " + e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Operation(summary = "Create room maintenance", description = "Schedule maintenance for a room")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Room maintenance scheduled successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid request data or room not available"),
        @ApiResponse(responseCode = "401", description = "Unauthorized"),
        @ApiResponse(responseCode = "403", description = "Forbidden - requires Superadmin or Accommodation Owner role")
    })
    @PostMapping(ADD_MAINTENANCE)
    public ResponseEntity<BaseResponseDTO<RoomResponseDTO>> createRoomMaintenance(
            @Valid @RequestBody CreateRoomMaintenanceRequestDTO maintenanceRequest,
            BindingResult bindingResult) {
        
        var baseResponseDTO = new BaseResponseDTO<RoomResponseDTO>();

        if (bindingResult.hasErrors()) {
            StringBuilder errorMessages = new StringBuilder();
            bindingResult.getAllErrors().forEach(error -> 
                errorMessages.append(error.getDefaultMessage()).append("; ")
            );

            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(errorMessages.toString());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }

        try {
            RoomResponseDTO result = propertyRestService.createRoomMaintenance(maintenanceRequest);

            baseResponseDTO.setStatus(HttpStatus.CREATED.value());
            baseResponseDTO.setMessage("Room maintenance scheduled successfully");
            baseResponseDTO.setTimestamp(new Date());
            baseResponseDTO.setData(result);
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            baseResponseDTO.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            baseResponseDTO.setMessage("Error scheduling room maintenance: " + e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}