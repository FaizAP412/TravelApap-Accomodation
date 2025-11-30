package apap.ti._5.accomodation_2306221352_be.restservice;

import apap.ti._5.accomodation_2306221352_be.model.AccommodationBooking;
import apap.ti._5.accomodation_2306221352_be.model.Property;
import apap.ti._5.accomodation_2306221352_be.model.Room;
import apap.ti._5.accomodation_2306221352_be.repository.AccommodationBookingRepository;
import apap.ti._5.accomodation_2306221352_be.repository.PropertyRepository;
import apap.ti._5.accomodation_2306221352_be.repository.RoomRepository;
import apap.ti._5.accomodation_2306221352_be.restdto.request.accomodationbooking.CreateAccomodationBookingRequestDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.request.accomodationbooking.UpdateAccomodationBookingRequestDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.request.accomodationbooking.UpdateBookingStatusRequestDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.response.accomodationbooking.AccommodationBookingResponseDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.response.accomodationbooking.BookingChartResponseDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.response.property.PropertyRevenueResponseDTO;
import lombok.RequiredArgsConstructor;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AccommodationBookingRestServiceImpl implements AccommodationBookingRestService {

    // @Autowired
    // private AccommodationBookingRepository bookingRepository;

    // @Autowired
    // private RoomRepository roomRepository;

    // @Autowired
    // private PropertyRepository propertyRepository;

    private final AccommodationBookingRepository bookingRepository;
    private final RoomRepository roomRepository;
    private final PropertyRepository propertyRepository;
    private final ExternalApiService externalApiService;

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
     * Check if current user is Customer
     */
    private boolean isCustomer() {
        return "Customer".equals(getCurrentUserRole());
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

    public long countAllBookings() {
        return bookingRepository.count();
    }

    @Override
    public List<AccommodationBookingResponseDTO> getAllBookings() {
        // Update statuses before fetching
        updateBookingStatuses();
        
        List<AccommodationBooking> bookings = bookingRepository.findAllByOrderByBookingIDDesc();
        
        // Apply RBAC filtering
        if (isCustomer()) {
            // Customer: only see their own bookings
            String userId = getCurrentUserId();
            bookings = bookings.stream()
                    .filter(b -> userId.equals(b.getCustomerID().toString()))
                    .collect(Collectors.toList());
        } else if (isAccommodationOwner()) {
            // Accommodation Owner: only see bookings for their properties
            String userId = getCurrentUserId();
            bookings = bookings.stream()
                    .filter(b -> {
                        String ownerId = b.getRoom().getRoomType().getProperty().getOwnerID().toString();
                        return userId.equals(ownerId);
                    })
                    .collect(Collectors.toList());
        }
        // Superadmin: see all bookings (no filter)
        
        return bookings.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<AccommodationBookingResponseDTO> getAllBookingsWithFilter(Integer status, String searchTerm) {
        // Update statuses before fetching
        updateBookingStatuses();
        
        List<AccommodationBooking> bookings;
        
        if (status != null && searchTerm != null && !searchTerm.trim().isEmpty()) {
            // Both filters applied
            bookings = bookingRepository.findByStatusAndSearchTermAllBookings(status, searchTerm.trim());
        } else if (status != null) {
            // Only status filter
            bookings = bookingRepository.findAllByStatusOrderByBookingIDDesc(status);
        } else if (searchTerm != null && !searchTerm.trim().isEmpty()) {
            // Only search term filter
            bookings = bookingRepository.findByPropertyNameOrRoomNumberAllBookings(searchTerm.trim());
        } else {
            // No filters
            bookings = bookingRepository.findAllByOrderByBookingIDDesc();
        }
        
        // Apply RBAC filtering
        if (isCustomer()) {
            // Customer: only see their own bookings
            String userId = getCurrentUserId();
            bookings = bookings.stream()
                    .filter(b -> userId.equals(b.getCustomerID()))
                    .collect(Collectors.toList());
        } else if (isAccommodationOwner()) {
            // Accommodation Owner: only see bookings for their properties
            String userId = getCurrentUserId();
            bookings = bookings.stream()
                    .filter(b -> {
                        String ownerId = b.getRoom().getRoomType().getProperty().getOwnerID().toString();
                        return userId.equals(ownerId);
                    })
                    .collect(Collectors.toList());
        }
        // Superadmin: see all bookings (no filter)
        
        return bookings.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public AccommodationBookingResponseDTO getBookingByID(UUID id) {
        AccommodationBooking booking = bookingRepository.findById(id)
                .orElse(null);
        
        if (booking == null) {
            return null;
        }
        
        // Apply RBAC check
        if (isCustomer()) {
            // Customer: only see their own bookings
            String userId = getCurrentUserId();
            if (userId == null || !userId.equals(booking.getCustomerID().toString())) {
                return null; // Not authorized
            }
        } else if (isAccommodationOwner()) {
            // Accommodation Owner: only see bookings for their properties
            String userId = getCurrentUserId();
            String ownerId = booking.getRoom().getRoomType().getProperty().getOwnerID().toString();
            if (userId == null || !userId.equals(ownerId)) {
                return null; // Not authorized
            }
        }
        // Superadmin: can see all bookings
        
        return convertToDetailDTO(booking);
    }

    @Override
    public AccommodationBookingResponseDTO createNewBooking(CreateAccomodationBookingRequestDTO bookingRequest) {
        Room room = roomRepository.findById(bookingRequest.getRoomID()).orElse(null);
        if (room == null) {
            throw new IllegalArgumentException("Room not found with ID: " + bookingRequest.getRoomID());
        }

        // Parse dates dengan format constant
        LocalDate checkInDateParsed = LocalDate.parse(bookingRequest.getCheckInDate());
        LocalDate checkOutDateParsed = LocalDate.parse(bookingRequest.getCheckOutDate());
        LocalDateTime checkInDateTime = checkInDateParsed.atTime(14, 0, 0); // 14:00
        LocalDateTime checkOutDateTime = checkOutDateParsed.atTime(12, 0, 0); // 12:00

        // Validasi check-out tidak boleh lebih awal dari check-in
        if (checkOutDateTime.isBefore(checkInDateTime) || checkOutDateTime.isEqual(checkInDateTime)) {
            throw new IllegalArgumentException("Check-out date must be after check-in date. Minimum 1 day booking required");
        }

        // Validasi check-in tidak boleh sebelum hari ini
        LocalDateTime now = LocalDateTime.now();
        if (checkInDateTime.isBefore(now)) {
            throw new IllegalArgumentException("Check-in date cannot be in the past");
        }

        // Validasi tidak ada conflict dengan booking lain
        List<AccommodationBooking> conflicts = bookingRepository.findConflictingBookings(
            bookingRequest.getRoomID(),
            checkInDateTime,
            checkOutDateTime
        );
        if (!conflicts.isEmpty()) {
            throw new IllegalArgumentException("Room is already booked during this period");
        }

        // Validasi tidak ada conflict dengan jadwal maintenance
        if (room.getMaintenanceStart() != null && room.getMaintenanceEnd() != null) {
            if ((checkInDateTime.isBefore(room.getMaintenanceEnd()) && checkOutDateTime.isAfter(room.getMaintenanceStart()))) {
                throw new IllegalArgumentException("Room is under maintenance during this period");
            }
        }

        // Validasi capacity tidak boleh melebihi room type capacity
        if (bookingRequest.getCapacity() > room.getRoomType().getCapacity()) {
            throw new IllegalArgumentException("Capacity exceeds room type maximum capacity of " + room.getRoomType().getCapacity());
        }

        // Hitung total days
        int totalDays = (int) java.time.temporal.ChronoUnit.DAYS.between(checkInDateParsed, checkOutDateParsed);

        // Hitung total price
        long pricePerDay = room.getRoomType().getPrice();
        long totalPrice = pricePerDay * totalDays;
        if (bookingRequest.getIsBreakfast()) {
            totalPrice += 50000L * totalDays; // Add Rp50.000 per day for breakfast
        }

        // Create booking (bookingID will be auto-generated by @PrePersist)
        AccommodationBooking booking = AccommodationBooking.builder()
                .checkInDate(checkInDateTime)
                .checkOutDate(checkOutDateTime)
                .totalDays(totalDays)
                .totalPrice(totalPrice)
                .status(0) // Waiting for Payment
                .customerID(bookingRequest.getCustomerID())
                .customerName(bookingRequest.getCustomerName())
                .customerEmail(bookingRequest.getCustomerEmail())
                .customerPhone(bookingRequest.getCustomerPhone())
                .isBreakfast(bookingRequest.getIsBreakfast())
                .capacity(bookingRequest.getCapacity())
                .room(room)
                .build();

        AccommodationBooking savedBooking = bookingRepository.save(booking);
        try {
            String propertyName = room.getRoomType().getProperty().getPropertyName();
            externalApiService.createBill(
                bookingRequest.getCustomerID().toString(),  // Customer ID
                savedBooking.getBookingID().toString(),     // Booking ID sebagai Service Reference
                totalPrice,                                  // Total harga
                propertyName                                 // Nama property untuk deskripsi
            );
        } catch (Exception e) {
            // Jika gagal membuat bill, hapus booking yang sudah dibuat (rollback manual)
            bookingRepository.delete(savedBooking);
            throw new IllegalStateException("Gagal membuat tagihan (Bill Service Error). Booking dibatalkan. Detail: " + e.getMessage());
        }

        return convertToDetailDTO(savedBooking);
    }

    @Override
    public AccommodationBookingResponseDTO updateBooking(UpdateAccomodationBookingRequestDTO request) {
        // Validasi booking exists
        AccommodationBooking booking = bookingRepository.findById(request.getBookingID()).orElse(null);
        if (booking == null) {
            throw new IllegalArgumentException("Booking not found with ID: " + request.getBookingID());
        }

        // Validasi only status 0 (Waiting for Payment) atau 1 (Payment Confirmed) dapat diupdate
        if (booking.getStatus() != 0 && booking.getStatus() != 1) {
            throw new IllegalArgumentException("Only bookings with status 'Waiting for Payment' or 'Payment Confirmed' can be updated");
        }

        // Validasi tidak ada extra pay atau refund
        if (booking.getExtraPay() > 0 || booking.getRefund() > 0) {
            throw new IllegalArgumentException("Cannot update booking with extra payment or refund");
        }

        // Validasi room exists
        Room newRoom = roomRepository.findById(request.getRoomID()).orElse(null);
        if (newRoom == null) {
            throw new IllegalArgumentException("Room not found with ID: " + request.getRoomID());
        }

        LocalDateTime checkInDateTime = request.getCheckInDate().atTime(14, 0, 0);
        LocalDateTime checkOutDateTime = request.getCheckOutDate().atTime(12, 0, 0);

        // Validasi check-out tidak boleh lebih awal dari check-in
        if (checkOutDateTime.isBefore(checkInDateTime) || checkOutDateTime.isEqual(checkInDateTime)) {
            throw new IllegalArgumentException("Check-out date must be after check-in date. Minimum 1 day booking required");
        }

        // Validasi check-in tidak boleh sebelum hari ini
        LocalDateTime now = LocalDateTime.now();
        if (checkInDateTime.isBefore(now)) {
            throw new IllegalArgumentException("Check-in date cannot be in the past");
        }

        // Validasi tidak ada conflict dengan booking lain (exclude current booking)
        List<AccommodationBooking> conflicts = bookingRepository.findConflictingBookings(
            request.getRoomID(),
            checkInDateTime,
            checkOutDateTime
        );
        // Filter out current booking from conflicts
        conflicts = conflicts.stream()
                .filter(b -> !b.getBookingID().equals(request.getBookingID()))
                .collect(java.util.stream.Collectors.toList());
        
        if (!conflicts.isEmpty()) {
            throw new IllegalArgumentException("Room is already booked during this period");
        }

        // Validasi tidak ada conflict dengan jadwal maintenance
        if (newRoom.getMaintenanceStart() != null && newRoom.getMaintenanceEnd() != null) {
            if ((checkInDateTime.isBefore(newRoom.getMaintenanceEnd()) && checkOutDateTime.isAfter(newRoom.getMaintenanceStart()))) {
                throw new IllegalArgumentException("Room is under maintenance during this period");
            }
        }

        // Validasi capacity tidak boleh melebihi room type capacity
        if (request.getCapacity() > newRoom.getRoomType().getCapacity()) {
            throw new IllegalArgumentException("Capacity exceeds room type maximum capacity of " + newRoom.getRoomType().getCapacity());
        }

        // Hitung total days baru
        int totalDaysNew = (int) java.time.temporal.ChronoUnit.DAYS.between(checkInDateTime.toLocalDate(), checkOutDateTime.toLocalDate());

        // Hitung total price lama (sebelum update)
        long totalPriceOld = booking.getTotalPrice();

        // Hitung total price baru dengan mempertimbangkan perubahan room dan breakfast
        long pricePerDayNew = newRoom.getRoomType().getPrice();
        long totalPriceNew = pricePerDayNew * totalDaysNew;
        
        boolean breakfastNew = request.getIsBreakfast();
        boolean breakfastOld = booking.isBreakfast();

        // Add breakfast cost untuk hari-hari baru
        if (breakfastNew != breakfastOld && breakfastNew) {
            totalPriceNew += 50000L * totalDaysNew;
        }

        // Hitung extra pay atau refund
        long extraPayAmount;
        long refundAmount;
        int newStatus;

        if (totalPriceNew > totalPriceOld) {
            // Harga naik = ada extra pay
            extraPayAmount = totalPriceNew - totalPriceOld;
            refundAmount = 0L;
            newStatus = 0;
        } else if (totalPriceNew < totalPriceOld) {
            // Harga turun = ada refund
            refundAmount = totalPriceOld - totalPriceNew;
            extraPayAmount = 0L;
            newStatus = 3;
        } else {
            // Harga sama
            extraPayAmount = 0L;
            refundAmount = 0L;
            newStatus = booking.getStatus();
        }

        // Update booking
        booking.setCheckInDate(checkInDateTime);
        booking.setCheckOutDate(checkOutDateTime);
        booking.setTotalDays(totalDaysNew);
        booking.setTotalPrice(totalPriceNew);
        booking.setBreakfast(breakfastNew);
        booking.setCapacity(request.getCapacity());
        booking.setCustomerID(request.getCustomerID());
        booking.setRoom(newRoom);
        booking.setRefund(refundAmount);
        booking.setExtraPay(extraPayAmount);
        booking.setStatus(newStatus);
        booking.setUpdatedAt(LocalDateTime.now());

        AccommodationBooking updatedBooking = bookingRepository.save(booking);

        return convertToDetailDTO(updatedBooking);
    }

    @Override
    public AccommodationBookingResponseDTO payBooking(UpdateBookingStatusRequestDTO request) {
        // Validasi booking exists
        AccommodationBooking booking = bookingRepository.findById(request.getBookingID()).orElse(null);
        if (booking == null) {
            throw new IllegalArgumentException("Booking not found with ID: " + request.getBookingID());
        }

        // Validasi hanya status 0 atau status 1 dengan extra pay yang bisa dipay
        if (booking.getStatus() == 0) {
            // Status 0: bisa dibayar (dengan atau tanpa extra pay)
            // OK
        } else if (booking.getStatus() == 1 && booking.getExtraPay() > 0) {
            // Status 1 dengan extra pay: bisa bayar extra pay
            // OK
        } else {
            throw new IllegalArgumentException("Booking cannot be paid. Invalid status or no payment required");
        }

        // Get property untuk update income
        Property property = booking.getRoom().getRoomType().getProperty();
        long currentIncome = property.getIncome() > 0 ? property.getIncome() : 0;

        // Hitung income yang ditambahkan
        long incomeToAdd = 0;
        
        if (booking.getStatus() == 0) {
            // Status 0: bayar full total price (termasuk extra pay jika ada)
            incomeToAdd = booking.getTotalPrice();
            booking.setStatus(1); // Change to Payment Confirmed
        } else if (booking.getStatus() == 1 && booking.getExtraPay() > 0) {
            // Status 1 dengan extra pay: hanya bayar extra pay
            incomeToAdd = booking.getExtraPay();
            booking.setExtraPay(0L); // Reset extra pay
            // Status tetap 1
        }

        booking.setUpdatedAt(LocalDateTime.now());

        // Update property income
        property.setIncome((int)(currentIncome + incomeToAdd));
        property.setUpdatedAt(LocalDateTime.now());

        // Save updates
        AccommodationBooking updatedBooking = bookingRepository.save(booking);
        propertyRepository.save(property);

        return convertToDetailDTO(updatedBooking);
    }

    @Override
    public AccommodationBookingResponseDTO updatePaymentStatus(UpdateBookingStatusRequestDTO request) {
        // Validasi booking exists
        AccommodationBooking booking = bookingRepository.findById(request.getBookingID()).orElse(null);
        if (booking == null) {
            throw new IllegalArgumentException("Booking not found with ID: " + request.getBookingID());
        }

        // Validasi hanya status 0 (Waiting for Payment) yang bisa diupdate oleh Bill service
        if (booking.getStatus() != 0) {
            throw new IllegalArgumentException("Only bookings with status 'Waiting for Payment' can be updated");
        }

        // Get property untuk update income
        Property property = booking.getRoom().getRoomType().getProperty();
        long currentIncome = property.getIncome() > 0 ? property.getIncome() : 0;

        // Tambahkan total price ke income property
        long incomeToAdd = booking.getTotalPrice();
        
        // Update booking status menjadi Payment Confirmed
        booking.setStatus(1);
        booking.setUpdatedAt(LocalDateTime.now());

        // Update property income
        property.setIncome((int)(currentIncome + incomeToAdd));
        property.setUpdatedAt(LocalDateTime.now());

        // Save updates
        AccommodationBooking updatedBooking = bookingRepository.save(booking);
        propertyRepository.save(property);

        return convertToDetailDTO(updatedBooking);
    }

    @Override
    public AccommodationBookingResponseDTO cancelBooking(UpdateBookingStatusRequestDTO request) {
        // Validasi booking exists
        AccommodationBooking booking = bookingRepository.findById(request.getBookingID()).orElse(null);
        if (booking == null) {
            throw new IllegalArgumentException("Booking not found with ID: " + request.getBookingID());
        }

        // Validasi hanya status 0, 1, 3 yang bisa dibatalkan
        if (booking.getStatus() != 0 && booking.getStatus() != 1 && booking.getStatus() != 3) {
            throw new IllegalArgumentException("Only bookings with status 'Waiting for Payment', 'Payment Confirmed', or 'Request Refund' can be cancelled");
        }

        // Get property untuk update income
        Property property = booking.getRoom().getRoomType().getProperty();
        long currentIncome = property.getIncome() > 0 ? property.getIncome() : 0;

        // Calculate income adjustment based on status
        long incomeToDeduct = 0;
        
        if (booking.getStatus() == 0) {
            // Status 0 (Waiting for Payment):
            // - Jika ada extra pay: deduct totalPrice dari yang dibayar (status 1) - extraPay
            // - Jika tidak ada extra pay: tidak ada deduction (belum dibayar)
            if (booking.getExtraPay() > 0) {
                // Ada extra pay dari update status 1
                // Deduct: totalPrice sebelum (status 1) - extraPay
                long oldTotalPrice = booking.getTotalPrice() - booking.getExtraPay();
                incomeToDeduct = oldTotalPrice;
            }
            // Jika tidak ada extra pay, income tidak berkurang (belum ada pembayaran)
        } else if (booking.getStatus() == 1) {
            // Status 1 (Payment Confirmed): deduct full totalPrice
            incomeToDeduct = booking.getTotalPrice();
        } else if (booking.getStatus() == 3) {
            // Status 3 (Request Refund): deduct totalPrice + refund
            incomeToDeduct = booking.getTotalPrice();
            if (booking.getRefund() > 0) {
                incomeToDeduct += booking.getRefund();
            }
        }

        // Update booking status
        booking.setStatus(2); // Changed to Cancelled (status 2)
        booking.setUpdatedAt(LocalDateTime.now());

        // Update property income
        property.setIncome(Math.max(0, (int)(currentIncome - incomeToDeduct)));
        property.setUpdatedAt(LocalDateTime.now());

        // Save updates
        AccommodationBooking updatedBooking = bookingRepository.save(booking);
        propertyRepository.save(property);

        return convertToDetailDTO(updatedBooking);
    }

    @Override
    public AccommodationBookingResponseDTO refundBooking(UpdateBookingStatusRequestDTO request) {
        // Validasi booking exists
        AccommodationBooking booking = bookingRepository.findById(request.getBookingID()).orElse(null);
        if (booking == null) {
            throw new IllegalArgumentException("Booking not found with ID: " + request.getBookingID());
        }

        // Validasi ada refund amount dan status 3
        if (booking.getRefund() <= 0) {
            throw new IllegalArgumentException("No refund amount available for this booking");
        }
        
        if (booking.getStatus() != 3) {
            throw new IllegalArgumentException("Only bookings with status 'Request Refund' can be refunded");
        }

        // Get property untuk update income
        Property property = booking.getRoom().getRoomType().getProperty();
        long currentIncome = property.getIncome() > 0 ? property.getIncome() : 0;

        // Deduct refund from property income
        property.setIncome(Math.max(0, (int)(currentIncome - booking.getRefund())));
        property.setUpdatedAt(LocalDateTime.now());

        // Reset refund amount
        booking.setRefund(0L);
        booking.setStatus(4); // Change to Done setelah refund
        booking.setUpdatedAt(LocalDateTime.now());

        // Save updates
        AccommodationBooking updatedBooking = bookingRepository.save(booking);
        propertyRepository.save(property);

        return convertToDetailDTO(updatedBooking);
    }

    @Override
    public void updateBookingStatuses() {
        LocalDateTime now = LocalDateTime.now();
        
        // 1. Update Confirmed bookings (status=1) to Done (status=4) jika check-in sudah terlewat
        List<AccommodationBooking> confirmedBookings = bookingRepository.findBookingsNeedingStatusUpdate(now);
        for (AccommodationBooking booking : confirmedBookings) {
            if (booking.getStatus() == 1) {
                booking.setStatus(4); // Change to Done
                booking.setUpdatedAt(LocalDateTime.now());
                bookingRepository.save(booking);
            }
        }
        
        // 2. Update Request Refund (status=3) to Done (status=4) jika check-in sudah terlewat
        //    dan kurangi income dengan refund amount
        List<AccommodationBooking> refundBookings = bookingRepository.findByStatusAndCheckInDateBefore(3, now);
        for (AccommodationBooking booking : refundBookings) {
            if (booking.getStatus() == 3) {
                Property property = booking.getRoom().getRoomType().getProperty();
                long currentIncome = property.getIncome() > 0 ? property.getIncome() : 0;
                
                // Deduct refund from property income
                if (booking.getRefund() > 0) {
                    property.setIncome(Math.max(0, (int)(currentIncome - booking.getRefund())));
                    property.setUpdatedAt(LocalDateTime.now());
                    propertyRepository.save(property);
                }
                
                booking.setStatus(4); // Change to Done
                booking.setRefund(0L); // Refund sudah diproses
                booking.setUpdatedAt(LocalDateTime.now());
                bookingRepository.save(booking);
            }
        }
        
        // 3. Cancel bookings with status 0 (Pending) jika check-in sudah terlewat
        List<AccommodationBooking> bookingsToCancel = bookingRepository.findBookingsToCancel(now);
        for (AccommodationBooking booking : bookingsToCancel) {
            if (booking.getStatus() == 0) {
                Property property = booking.getRoom().getRoomType().getProperty();
                long currentIncome = property.getIncome() > 0 ? property.getIncome() : 0;
                
                // Jika ada extra pay (dari update status 1), deduct extra pay dari income
                long incomeToDeduct = 0;
                if (booking.getExtraPay() > 0) {
                    // Ada extra pay: deduct harga lama (sebelum ada extra pay)
                    long oldTotalPrice = booking.getTotalPrice() - booking.getExtraPay();
                    incomeToDeduct = oldTotalPrice;
                }
                
                // Update property income
                if (incomeToDeduct > 0) {
                    property.setIncome(Math.max(0, (int)(currentIncome - incomeToDeduct)));
                    property.setUpdatedAt(LocalDateTime.now());
                    propertyRepository.save(property);
                }
                
                booking.setStatus(2); // Change to Cancelled
                booking.setUpdatedAt(LocalDateTime.now());
                bookingRepository.save(booking);
            }
        }
    }

    @Override
    public BookingChartResponseDTO getRevenueChart(Integer month, Integer year) {
        // Validasi month dan year
        if (month == null || month < 1 || month > 12) {
            month = LocalDateTime.now().getMonthValue();
        }
        if (year == null || year < 2000) {
            year = LocalDateTime.now().getYear();
        }

        // Get all properties
        List<Property> allProperties = propertyRepository.findAll();

        // Get revenue data from database (hanya properti dengan revenue)
        List<Object[]> revenueData = bookingRepository.getRevenueByPropertyPerMonth(month, year);

        // Convert Object[] to PropertyRevenueDTO
        List<PropertyRevenueResponseDTO> propertyRevenues = new java.util.ArrayList<>();

        // Create map dari revenue data untuk quick lookup
        java.util.Map<java.util.UUID, Long> revenueMap = new java.util.HashMap<>();
        for (Object[] row : revenueData) {
            java.util.UUID propertyID = (java.util.UUID) row[0];
            Long revenue = ((Number) row[2]).longValue();
            revenueMap.put(propertyID, revenue);
        }

        // Loop semua properti dan tambah ke list
        for (Property property : allProperties) {
            Long revenue = revenueMap.getOrDefault(property.getPropertyID(), 0L);
            propertyRevenues.add(PropertyRevenueResponseDTO.builder()
                    .propertyID(property.getPropertyID())
                    .propertyName(property.getPropertyName())
                    .revenue(revenue)
                    .build());
        }

        // Sort by revenue descending (optional, tapi lebih bagus)
        propertyRevenues.sort((a, b) -> Long.compare(b.getRevenue(), a.getRevenue()));

        // Calculate total revenue
        Long totalRevenue = propertyRevenues.stream()
                .mapToLong(PropertyRevenueResponseDTO::getRevenue)
                .sum();

        return BookingChartResponseDTO.builder()
                .month(month)
                .year(year)
                .propertyRevenues(propertyRevenues)
                .totalRevenue(totalRevenue)
                .build();
    }

    private AccommodationBookingResponseDTO convertToDTO(AccommodationBooking booking) {
        String propertyName = booking.getRoom().getRoomType().getProperty().getPropertyName();
        UUID propertyID = booking.getRoom().getRoomType().getProperty().getPropertyID();
        String roomNumber = booking.getRoom().getRoomNumber();
        UUID roomID = booking.getRoom().getRoomID();
        
        return AccommodationBookingResponseDTO.builder()
                .bookingID(booking.getBookingID())
                .customerID(booking.getCustomerID())
                .propertyName(propertyName)
                .propertyID(propertyID)
                .roomNumber(roomNumber)
                .roomID(roomID)
                .checkInDate(booking.getCheckInDate())
                .checkOutDate(booking.getCheckOutDate())
                .totalPrice(booking.getTotalPrice())
                .status(booking.getStatus())
                .createdDate(booking.getCreatedDate())
                .build();
    }

    private AccommodationBookingResponseDTO convertToDetailDTO(AccommodationBooking booking) {
        return AccommodationBookingResponseDTO.builder()
                .bookingID(booking.getBookingID())
                .checkInDate(booking.getCheckInDate())
                .checkOutDate(booking.getCheckOutDate())
                .totalDays(booking.getTotalDays())
                .totalPrice(booking.getTotalPrice())
                .status(booking.getStatus())
                .customerID(booking.getCustomerID())
                .customerName(booking.getCustomerName())
                .customerEmail(booking.getCustomerEmail())
                .customerPhone(booking.getCustomerPhone())
                .isBreakfast(booking.isBreakfast())
                .refund(booking.getRefund())
                .extraPay(booking.getExtraPay())
                .capacity(booking.getCapacity())
                .roomID(booking.getRoom().getRoomID())
                .roomNumber(booking.getRoom().getRoomNumber())
                .roomTypeName(booking.getRoom().getRoomType().getName())
                .propertyID(booking.getRoom().getRoomType().getProperty().getPropertyID())
                .propertyName(booking.getRoom().getRoomType().getProperty().getPropertyName())
                .createdDate(booking.getCreatedDate())
                .updatedAt(booking.getUpdatedAt())
                .build();
    }
}