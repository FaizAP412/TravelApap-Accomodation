package apap.ti._5.accomodation_2306221352_be.restservice;

import apap.ti._5.accomodation_2306221352_be.model.Property;
import apap.ti._5.accomodation_2306221352_be.model.RoomType;
import apap.ti._5.accomodation_2306221352_be.model.Room;
import apap.ti._5.accomodation_2306221352_be.repository.AccommodationBookingRepository;
import apap.ti._5.accomodation_2306221352_be.repository.PropertyRepository;
import apap.ti._5.accomodation_2306221352_be.repository.RoomTypeRepository;
import apap.ti._5.accomodation_2306221352_be.repository.RoomRepository;
import apap.ti._5.accomodation_2306221352_be.restdto.external.UserProfileDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.request.property.*;
import apap.ti._5.accomodation_2306221352_be.restdto.request.room.CreateRoomMaintenanceRequestDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.request.roomtype.UpdateRoomTypeRequestDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.request.roomtype.CreateRoomTypeRequestDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.response.property.PropertyResponseDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.response.room.RoomResponseDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.response.roomtype.RoomTypeResponseDTO;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cglib.core.Local;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class PropertyRestServiceImpl implements PropertyRestService {

    @Autowired
    private PropertyRepository propertyRepository;

    @Autowired
    private RoomTypeRepository roomTypeRepository;

    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    private AccommodationBookingRepository bookingRepository;

    @Autowired
    private ExternalApiService externalApiService;

    // ===== Helper methods untuk extract JWT info dari SecurityContextHolder =====
    
    /**
     * Get current user's role from JWT token in SecurityContext
     */
    private String getCurrentUserRole() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getAuthorities() != null 
            && !authentication.getAuthorities().isEmpty()) {
            return authentication.getAuthorities().iterator().next().getAuthority();
        }
        return null;
    }

    /**
     * Get current user's ID from JWT token in SecurityContext
     */
    @SuppressWarnings("unchecked")
    private String getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getDetails() instanceof Map) {
            Map<String, String> details = (Map<String, String>) authentication.getDetails();
            return details.get("userId");
        }
        return null;
    }

    /**
     * Check if current user is Accommodation Owner
     */
    private boolean isAccommodationOwner() {
        return "Accomodation Owner".equals(getCurrentUserRole());
    }

    /**
     * Check if current user is Superadmin
     */
    private boolean isSuperadmin() {
        return "Superadmin".equals(getCurrentUserRole());
    }

    /**
     * Verify if current user owns the property
     */
    private void verifyOwnership(String propertyOwnerId) {
        if (isAccommodationOwner()) {
            String userId = getCurrentUserId();
            if (!userId.equals(propertyOwnerId)) {
                throw new SecurityException("You can only access properties you own");
            }
        }
    }

    // Test External API
    @Override
    public UserProfileDTO getUserProfile() {
        String userIdStr = getCurrentUserId();
        UserProfileDTO userProfile = externalApiService.getUserProfile(userIdStr);
        return userProfile;
    }

    @Override
    public long countAllProperties() {
        return propertyRepository.count();
    }

    @Override
    public List<PropertyResponseDTO> getAllProperties() {
        // Special logic: Accommodation Owner hanya bisa lihat property miliknya
        if (isAccommodationOwner()) {
            String userId = getCurrentUserId();
            UUID ownerUUID = UUID.fromString(userId);
            return propertyRepository.findByOwnerID(ownerUUID)
                    .stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());
        }
        
        // Superadmin dan Customer: lihat semua property
        return propertyRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<PropertyResponseDTO> getAllPropertiesWithFilter(String name, Integer type, Integer status, String sortOrder) {
        Sort.Direction direction = "ASC".equalsIgnoreCase(sortOrder) ? Sort.Direction.ASC : Sort.Direction.DESC;
        Sort sort = Sort.by(direction, "updatedAt");
        
        List<Property> properties = propertyRepository.findByNameTypeAndStatus(name, type, status, sort);
        
        return properties.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public PropertyResponseDTO getPropertyByID(String id) {
        Property property = propertyRepository.findById(id).orElse(null);
        return property != null ? convertToDTO(property) : null;
    }

    @Override
    public PropertyResponseDTO getPropertyDetailByID(String id, LocalDate checkInDate, LocalDate checkOutDate) {
        Property property = propertyRepository.findById(id).orElse(null);
        if (property == null) {
            throw new IllegalArgumentException("Property not found with ID: " + id);
        }

        // Convert property dengan tanggal check-in dan check-out untuk perhitungan availability
        PropertyResponseDTO propertyDTO = PropertyResponseDTO.builder()
                .propertyID(property.getPropertyID())
                .propertyName(property.getPropertyName())
                .type(property.getType())
                .address(property.getAddress())
                .province(property.getProvince())
                .description(property.getDescription())
                .totalRoom(property.getTotalRoom())
                .activeStatus(property.getActiveStatus())
                .income(property.getIncome())
                .ownerName(property.getOwnerName())
                .ownerID(property.getOwnerID())
                .createdAt(property.getCreatedAt())
                .updatedAt(property.getUpdatedAt())
                .build();

        // Set room types dengan perhitungan availability berdasarkan tanggal
        List<RoomTypeResponseDTO> roomTypeDTOs = property.getListRoomType().stream()
                .filter(roomType -> roomType.getDeletedAt() == null)
                .map(roomType -> convertRoomTypeToDTO(roomType, checkInDate, checkOutDate))
                .collect(Collectors.toList());

        propertyDTO.setListRoomType(roomTypeDTOs);
        return propertyDTO;
    }

    private RoomResponseDTO convertRoomToDTO(Room room, LocalDate checkInDate, LocalDate checkOutDate) {
        // Check availability berdasarkan tanggal
        // Jika ada booking pada tanggal tersebut, availability_status = 0, else = 1
        // Asumsi: Perlu query ke Booking table untuk cek

        int availabilityStatus = 1;
        availabilityStatus = checkRoomAvailability(room.getRoomID(), checkInDate, checkOutDate);

        return RoomResponseDTO.builder()
                .roomID(room.getRoomID())
                .roomNumber(room.getRoomNumber())
                .status(room.getActiveRoom())
                .availabilityStatus(availabilityStatus)
                .maintenanceStart(room.getMaintenanceStart())
                .maintenanceEnd(room.getMaintenanceEnd())
                .build();
    }

    private int checkRoomAvailability(String roomID, LocalDate checkInDate, LocalDate checkOutDate) {
        if (checkInDate == null || checkOutDate == null) {
            checkInDate = LocalDate.now();
            checkOutDate = LocalDate.now().plusDays(1);
        }

        // Query booking table untuk check apakah ada booking yang overlapping
        long bookingCount = bookingRepository.countOverlappingBookings(
                roomID,
                checkInDate.atStartOfDay(),
                checkOutDate.atStartOfDay()
        );

        return bookingCount == 0 ? 1 : 0;
    }

    @Override
    public PropertyResponseDTO createProperty(CreatePropertyRequestDTO propertyRequest) {
        validateNoDuplicateRoomTypeFloor(propertyRequest.getRoomTypes());

        String propertyID = generatePropertyID(propertyRequest.getType(), propertyRequest.getOwnerID());

        Property property = Property.builder()
                .propertyID(propertyID)
                .propertyName(propertyRequest.getPropertyName())
                .type(propertyRequest.getType())
                .address(propertyRequest.getAddress())
                .province(propertyRequest.getProvince())
                .description(propertyRequest.getDescription())
                .totalRoom(propertyRequest.getRoomTypes().stream().mapToInt(CreateRoomTypeRequestDTO::getQuantityRooms).sum())
                .activeStatus(1)
                .income(0)
                .ownerName(propertyRequest.getOwnerName())
                .ownerID(propertyRequest.getOwnerID())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        Property savedProperty = propertyRepository.save(property);

        int propertyCounter = Math.toIntExact(propertyRepository.count());
        List<RoomType> savedRoomTypes = new ArrayList<>();
        for (CreateRoomTypeRequestDTO roomTypeRequest : propertyRequest.getRoomTypes()) {
            String roomTypeID = generateRoomTypeID(propertyCounter, roomTypeRequest.getName(), roomTypeRequest.getFloor());

            RoomType roomType = RoomType.builder()
                    .roomTypeID(roomTypeID)
                    .name(roomTypeRequest.getName())
                    .price(roomTypeRequest.getPrice())
                    .description(roomTypeRequest.getDescription())
                    .capacity(roomTypeRequest.getCapacity())
                    .facility(roomTypeRequest.getFacility())
                    .floor(roomTypeRequest.getFloor())
                    .property(savedProperty)
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();

            RoomType savedRoomType = roomTypeRepository.save(roomType);
            savedRoomTypes.add(savedRoomType);

            List<Room> rooms = new ArrayList<>();
            for (int i = 1; i <= roomTypeRequest.getQuantityRooms(); i++) {
                String roomID = generateRoomID(propertyID, roomTypeRequest.getFloor(), i);
                String roomNumber = String.format("%d%02d", roomTypeRequest.getFloor(), i);

                Room room = Room.builder()
                        .roomID(roomID)
                        .roomNumber(roomNumber)
                        .activeRoom(1)
                        .availabilityStatus(1)
                        .roomType(savedRoomType)
                        .createdAt(LocalDateTime.now())
                        .updatedAt(LocalDateTime.now())
                        .build();

                roomRepository.save(room);
                rooms.add(room);
            }
            savedRoomType.setListRoom(rooms);
            roomTypeRepository.save(savedRoomType);
        }

        savedProperty.setListRoomType(savedRoomTypes);
        propertyRepository.save(savedProperty);

        return convertToDTO(savedProperty);
    }

    @Override
    public RoomTypeResponseDTO getRoomType(String id) {
        RoomType roomType = roomTypeRepository.findById(id).orElse(null);
        if (roomType == null) {
            throw new IllegalArgumentException("Room type not found with ID: " + id);
        }
        return convertRoomTypeToDTO(roomType, null, null);
    }

    @Override
    public PropertyResponseDTO updateProperty(UpdatePropertyRequestDTO propertyRequest) {
        Property property = propertyRepository.findById(propertyRequest.getPropertyID()).orElse(null);
        if (property == null) {
            throw new IllegalArgumentException("Property not found with ID: " + propertyRequest.getPropertyID());
        }

        // Update Property fields
        Property updatedProperty = property.toBuilder()
                .propertyName(propertyRequest.getPropertyName())
                .address(propertyRequest.getAddress())
                .description(propertyRequest.getDescription())
                .updatedAt(LocalDateTime.now())
                .build();

        Property savedProperty = propertyRepository.save(updatedProperty);

        // Update RoomTypes
        for (UpdateRoomTypeRequestDTO roomTypeRequest : propertyRequest.getRoomTypes()) {
            RoomType roomType = roomTypeRepository.findById(roomTypeRequest.getRoomTypeID()).orElse(null);
            if (roomType == null) {
                throw new IllegalArgumentException("Room type not found with ID: " + roomTypeRequest.getRoomTypeID());
            }

            RoomType updatedRoomType = roomType.toBuilder()
                    .capacity(roomTypeRequest.getCapacity())
                    .price(roomTypeRequest.getPrice())
                    .description(roomTypeRequest.getDescription())
                    .facility(roomTypeRequest.getFacility())
                    .updatedAt(LocalDateTime.now())
                    .build();

            roomTypeRepository.save(updatedRoomType);
        }

        return convertToDTO(savedProperty);
    }

    public boolean deletePropertyByID(String id) {
        Property property = propertyRepository.findById(id).orElse(null);
        if (property == null) {
            return false;
        }

        if (property.getActiveStatus() == 0) {
            return false;
        }

        long activeBooking = bookingRepository.countActiveBookings(id, LocalDateTime.now());
        if (activeBooking > 0) {
            return false;
        }
        property.setActiveStatus(0);
        property.setDeletedAt(LocalDateTime.now());
        propertyRepository.save(property);

        for (RoomType roomType : property.getListRoomType()) {
            for (Room room : roomType.getListRoom()) {
                room.setActiveRoom(0);
                roomRepository.save(room);
            }
        }
        return true;
    }

    @Override
    public List<RoomTypeResponseDTO> createNewRoomType(String propertyID, List<CreateRoomTypeRequestDTO> roomTypeRequests) {
        Property property = propertyRepository.findById(propertyID).orElse(null);
        if (property == null) {
            throw new IllegalArgumentException("Property not found with ID: " + propertyID);
        }

        if (property.getActiveStatus() == 0) {
            throw new IllegalArgumentException("Cannot add room type to inactive property");
        }
        
        validateNoDuplicateRoomTypeFloor(roomTypeRequests);
        validateNoDuplicateWithExistingRoomTypes(property, roomTypeRequests);

        List<RoomTypeResponseDTO> createdRoomTypes = new ArrayList<>();
        for (CreateRoomTypeRequestDTO request : roomTypeRequests) {
            int propertyCounter = Math.toIntExact(propertyRepository.count());
            String roomTypeID = generateRoomTypeID(propertyCounter, request.getName(), request.getFloor());

            RoomType roomType = RoomType.builder()
                    .roomTypeID(roomTypeID)
                    .name(request.getName())
                    .price(request.getPrice())
                    .description(request.getDescription())
                    .capacity(request.getCapacity())
                    .facility(request.getFacility())
                    .floor(request.getFloor())
                    .property(property)
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();

            RoomType savedRoomType = roomTypeRepository.save(roomType);

            List<Room> rooms = new ArrayList<>();
            for (int i = 1; i <= request.getQuantityRooms(); i++) {
                String roomID = generateRoomID(propertyID, request.getFloor(), i);
                String roomNumber = String.format("%d%02d", request.getFloor(), i);

                Room room = Room.builder()
                        .roomID(roomID)
                        .roomNumber(roomNumber)
                        .roomType(savedRoomType)
                        .activeRoom(1)
                        .availabilityStatus(1)
                        .createdAt(LocalDateTime.now())
                        .updatedAt(LocalDateTime.now())
                        .build();

                roomRepository.save(room);
                rooms.add(room);
            }

            savedRoomType.setListRoom(rooms);
            roomTypeRepository.save(savedRoomType);

            int totalRoomsAdded = property.getTotalRoom() + request.getQuantityRooms();
            property.setTotalRoom(totalRoomsAdded);
            propertyRepository.save(property);
            createdRoomTypes.add(convertRoomTypeToDTO(savedRoomType, null, null));
        }

        return createdRoomTypes;
    }

    @Override
    public RoomResponseDTO createRoomMaintenance(CreateRoomMaintenanceRequestDTO maintenanceRequest) {
        // Validasi Room exists
        Room room = roomRepository.findById(maintenanceRequest.getRoomID()).orElse(null);
        if (room == null) {
            throw new IllegalArgumentException("Room not found with ID: " + maintenanceRequest.getRoomID());
        }

        // Validasi Room aktif
        if (room.getActiveRoom() == 0) {
            throw new IllegalArgumentException("Cannot schedule maintenance for inactive room");
        }

        // Validasi tanggal end tidak boleh lebih awal dari start
        if (maintenanceRequest.getMaintenanceEnd().isBefore(maintenanceRequest.getMaintenanceStart())) {
            throw new IllegalArgumentException("Maintenance end date cannot be earlier than start date");
        }

        // Validasi tidak ada booking yang overlapping
        long overlappingBookings = roomRepository.countOverlappingBookingsForRoom(
            maintenanceRequest.getRoomID(),
            maintenanceRequest.getMaintenanceStart(),
            maintenanceRequest.getMaintenanceEnd()
        );

        if (overlappingBookings > 0) {
            throw new IllegalArgumentException("Cannot schedule maintenance. There are existing bookings during this period");
        }

        // Jika ada maintenance yang dijadwalkan di masa depan, replace dengan yang baru
        LocalDateTime now = LocalDateTime.now();
        if (room.getMaintenanceStart() != null && room.getMaintenanceStart().isAfter(now)) {
            // Ada maintenance yang dijadwalkan di masa depan, akan di-replace
        }

        // Update room dengan jadwal maintenance baru
        Room updatedRoom = room.toBuilder()
            .maintenanceStart(maintenanceRequest.getMaintenanceStart())
            .maintenanceEnd(maintenanceRequest.getMaintenanceEnd())
            .availabilityStatus(0) // Set to unavailable
            .updatedAt(LocalDateTime.now())
            .build();

        Room savedRoom = roomRepository.save(updatedRoom);

        return convertRoomToDTO(savedRoom, null, null);
    }

    private void validateNoDuplicateRoomTypeFloor(List<CreateRoomTypeRequestDTO> roomTypes) {
        Set<String> combinations = new HashSet<>();
        for (CreateRoomTypeRequestDTO roomType : roomTypes) {
            String key = roomType.getName() + "-" + roomType.getFloor();
            if (!combinations.add(key)) {
                throw new IllegalArgumentException("Duplicate room type '" + roomType.getName() + "' on floor " + roomType.getFloor());
            }
        }
    }

    private void validateNoDuplicateWithExistingRoomTypes(Property property, List<CreateRoomTypeRequestDTO> newRoomTypes) {
        for (CreateRoomTypeRequestDTO newRoomType : newRoomTypes) {
            for (RoomType existingRoomType : property.getListRoomType()) {
                String existingKey = existingRoomType.getName() + "-" + existingRoomType.getFloor();
                String newKey = newRoomType.getName() + "-" + newRoomType.getFloor();
                
                if (existingKey.equals(newKey)) {
                    throw new IllegalArgumentException(
                        "Room type '" + newRoomType.getName() + "' already exists on floor " + 
                        newRoomType.getFloor() + " in this property"
                    );
                }
            }
        }
    }

    private String generatePropertyID(int type, UUID ownerID) {
        String prefix = getPropertyPrefix(type);
        String ownerSuffix = ownerID.toString().substring(ownerID.toString().length() - 4).toUpperCase();
        long count = propertyRepository.count() + 1;

        return String.format("%s-%s-%03d", prefix, ownerSuffix, count);
    }

    private String getPropertyPrefix(int type) {
        switch (type) {
            case 1:
                return "HOT"; // Hotel
            case 2:
                return "VIL"; // Villa
            case 3:
                return "APT"; // Apartment
            default:
                return "PRO";
        }
    }

    private String generateRoomTypeID(int propertyCounter, String roomTypeName, int floor) {
        return String.format("%03d-%s-%d", propertyCounter, roomTypeName, floor);
    }

    private String generateRoomID(String propertyID, int floor, int unitNumber) {
        return String.format("%s-%d%02d", propertyID, floor, unitNumber);
    }

    private PropertyResponseDTO convertToDTO(Property property) {
        List<RoomTypeResponseDTO> roomTypeDTOs = property.getListRoomType().stream()
            .filter(roomType -> roomType.getDeletedAt() == null)
            .map(roomType -> convertRoomTypeToDTO(roomType, null, null))
            .collect(Collectors.toList());

        return PropertyResponseDTO.builder()
                .propertyID(property.getPropertyID())
                .propertyName(property.getPropertyName())
                .type(property.getType())
                .address(property.getAddress())
                .province(property.getProvince())
                .description(property.getDescription())
                .totalRoom(property.getTotalRoom())
                .activeStatus(property.getActiveStatus())
                .income(property.getIncome())
                .ownerName(property.getOwnerName())
                .ownerID(property.getOwnerID())
                .createdAt(property.getCreatedAt())
                .updatedAt(property.getUpdatedAt())
                .listRoomType(roomTypeDTOs)
                .build();
    }

    private RoomTypeResponseDTO convertRoomTypeToDTO(RoomType roomType, LocalDate checkInDate, LocalDate checkOutDate) {
        List<RoomResponseDTO> roomDTOs = roomType.getListRoom().stream()
                .filter(room -> room.getDeletedAt() == null)
                .map(room -> convertRoomToDTO(room, checkInDate, checkOutDate))
                .collect(Collectors.toList());

        return RoomTypeResponseDTO.builder()
                .roomTypeID(roomType.getRoomTypeID())
                .name(roomType.getName())
                .price(roomType.getPrice())
                .description(roomType.getDescription())
                .capacity(roomType.getCapacity())
                .facility(roomType.getFacility())
                .floor(roomType.getFloor())
                .rooms(roomDTOs)
                .build();
    }
}