package apap.ti._5.accomodation_2306221352_be;

import apap.ti._5.accomodation_2306221352_be.model.*;
import apap.ti._5.accomodation_2306221352_be.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@SpringBootApplication
public class Accomodation2306221352BeApplication {

    public static void main(String[] args) {
        SpringApplication.run(Accomodation2306221352BeApplication.class, args);
    }

    @Bean
    public CommandLineRunner initializeData(
            PropertyRepository propertyRepository,
            RoomTypeRepository roomTypeRepository,
            RoomRepository roomRepository,
            AccommodationBookingRepository bookingRepository,
            apap.ti._5.accomodation_2306221352_be.restservice.ExternalApiService externalApiService) {
        
        return args -> {
            // Check if data already exists
            if (propertyRepository.count() > 0) {
                System.out.println("✅ Data sudah ada, skip initialization");
                return;
            }

            System.out.println("🔄 Initializing dummy data...");

            // ==================== FETCH OWNERS FROM RENTAL-APP ====================
            System.out.println("🔄 Fetching Accommodation Owners from rental-app...");
            var owners = externalApiService.getAccommodationOwners();
            
            UUID ownerId1;
            UUID ownerId2;
            String ownerName1;
            String ownerName2;

            if (owners != null && owners.size() >= 2) {
                System.out.println("✅ Found " + owners.size() + " Accommodation Owners");
                ownerId1 = owners.get(0).getId();
                ownerId2 = owners.get(1).getId();
                ownerName1 = owners.get(0).getName();
                ownerName2 = owners.get(1).getName();
                System.out.println("   Owner 1: " + ownerName1 + " (" + ownerId1 + ")");
                System.out.println("   Owner 2: " + ownerName2 + " (" + ownerId2 + ")");
            } else {
                System.err.println("⚠️  Could not fetch owners from rental-app, using fallback UUIDs");
                ownerId1 = UUID.fromString("550e8400-e29b-41d4-a716-446655440001");
                ownerId2 = UUID.fromString("550e8400-e29b-41d4-a716-446655440002");
                ownerName1 = "Owner 1";
                ownerName2 = "Owner 2";
            }

            // ==================== CREATE PROPERTIES ====================
            Property prop1 = Property.builder()
                    .propertyID("HOT-E29B-001")
                    .propertyName("Hotel Mewah Jakarta")
                    .type(1)
                    .address("Jl. Sudirman No. 123, Jakarta Pusat")
                    .province(31)
                    .description("Hotel bintang lima dengan fasilitas lengkap di pusat kota")
                    .totalRoom(6)
                    .activeStatus(1)
                    .income(5000000)
                    .ownerName(ownerName1)
                    .ownerID(ownerId1)
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();

            Property prop2 = Property.builder()
                    .propertyID("VIL-E29B-002")
                    .propertyName("Bali Paradise Resort")
                    .type(2)
                    .address("Jl. Seminyak No. 456, Bali")
                    .province(8)
                    .description("Resort pantai dengan pemandangan laut yang indah")
                    .totalRoom(5)
                    .activeStatus(1)
                    .income(3500000)
                    .ownerName(ownerName2)
                    .ownerID(ownerId2)
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();

            Property prop3 = Property.builder()
                    .propertyID("HOT-E29B-003")
                    .propertyName("Yogyakarta Heritage Hotel")
                    .type(1)
                    .address("Jl. Malioboro No. 789, Yogyakarta")
                    .province(34)
                    .description("Hotel tradisional dengan sentuhan modern di dekat candi Borobudur")
                    .totalRoom(4)
                    .activeStatus(1)
                    .income(2000000)
                    .ownerName(ownerName1)
                    .ownerID(ownerId1)
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();

            Property prop4 = Property.builder()
                    .propertyID("APT-E29B-004")
                    .propertyName("Bandung Valley Apartment")
                    .type(3)
                    .address("Jl. Ranca Bali, Bandung")
                    .province(16)
                    .description("Apartemen modern dengan pemandangan gunung dan kebun teh")
                    .totalRoom(3)
                    .activeStatus(1)
                    .income(1500000)
                    .ownerName(ownerName2)
                    .ownerID(ownerId2)
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();

            var savedProps = propertyRepository.saveAll(List.of(prop1, prop2, prop3, prop4));
            System.out.println("✅ Properties created: 4");

            // ==================== CREATE ROOM TYPES ====================
            RoomType rt1 = RoomType.builder()
                    .roomTypeID("001-Standard Room-1")
                    .name("Standard Room")
                    .price(500000)
                    .description("Kamar standar dengan fasilitas dasar")
                    .capacity(2)
                    .facility("AC, WiFi, TV, Kamar Mandi")
                    .floor(1)
                    .property(savedProps.get(0))
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();

            RoomType rt2 = RoomType.builder()
                    .roomTypeID("001-Deluxe Room-5")
                    .name("Deluxe Room")
                    .price(750000)
                    .description("Kamar mewah dengan pemandangan kota")
                    .capacity(2)
                    .facility("AC, WiFi, TV, Jacuzzi, Mini Bar")
                    .floor(5)
                    .property(savedProps.get(0))
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();

            RoomType rt3 = RoomType.builder()
                    .roomTypeID("001-Suite Room-10")
                    .name("Suite Room")
                    .price(1500000)
                    .description("Kamar suite dengan ruang tamu terpisah")
                    .capacity(4)
                    .facility("AC, WiFi, TV, Jacuzzi, Mini Bar, Ruang Kerja")
                    .floor(10)
                    .property(savedProps.get(0))
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();

            RoomType rt4 = RoomType.builder()
                    .roomTypeID("002-Beach Bungalow-1")
                    .name("Beach Bungalow")
                    .price(1200000)
                    .description("Bungalow tepi pantai dengan akses langsung ke pantai")
                    .capacity(3)
                    .facility("AC, WiFi, TV, Kolam Air Tawar, Kursi Berjemur")
                    .floor(1)
                    .property(savedProps.get(1))
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();

            RoomType rt5 = RoomType.builder()
                    .roomTypeID("002-Ocean View Suite-3")
                    .name("Ocean View Suite")
                    .price(1800000)
                    .description("Suite dengan pemandangan laut spektakuler")
                    .capacity(4)
                    .facility("AC, WiFi, TV, Jacuzzi, Mini Bar, Balkon Pribadi")
                    .floor(3)
                    .property(savedProps.get(1))
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();

            RoomType rt6 = RoomType.builder()
                    .roomTypeID("003-Traditional Room-2")
                    .name("Traditional Room")
                    .price(400000)
                    .description("Kamar tradisional dengan dekorasi khas Yogyakarta")
                    .capacity(2)
                    .facility("AC, WiFi, TV, Peralatan Tradisional")
                    .floor(2)
                    .property(savedProps.get(2))
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();

            RoomType rt7 = RoomType.builder()
                    .roomTypeID("003-Garden View Room-1")
                    .name("Garden View Room")
                    .price(650000)
                    .description("Kamar dengan pemandangan taman yang asri")
                    .capacity(2)
                    .facility("AC, WiFi, TV, Teras, Taman Pribadi")
                    .floor(1)
                    .property(savedProps.get(2))
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();

            RoomType rt8 = RoomType.builder()
                    .roomTypeID("004-Mountain View Cabin-1")
                    .name("Mountain View Cabin")
                    .price(800000)
                    .description("Kabin dengan pemandangan gunung dan kebun teh")
                    .capacity(3)
                    .facility("AC, WiFi, TV, Teras Outdoor, Pemandangan Pegunungan")
                    .floor(1)
                    .property(savedProps.get(3))
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();

            var savedRoomTypes = roomTypeRepository.saveAll(List.of(rt1, rt2, rt3, rt4, rt5, rt6, rt7, rt8));
            System.out.println("✅ Room Types created: 8");

            // ==================== CREATE ROOMS ====================
            // Property 1 Rooms (Hotel Mewah Jakarta)
            Room room1 = Room.builder()
                    .roomID("HOT-E29B-001-101")
                    .roomNumber("101")
                    .activeRoom(0)
                    .availabilityStatus(0)
                    .roomType(savedRoomTypes.get(0))
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();

            Room room2 = Room.builder()
                    .roomID("HOT-E29B-001-102")
                    .roomNumber("102")
                    .activeRoom(0)
                    .availabilityStatus(0)
                    .roomType(savedRoomTypes.get(0))
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();

            Room room3 = Room.builder()
                    .roomID("HOT-E29B-001-501")
                    .roomNumber("501")
                    .activeRoom(0)
                    .availabilityStatus(0)
                    .roomType(savedRoomTypes.get(1))
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();

            Room room4 = Room.builder()
                    .roomID("HOT-E29B-001-502")
                    .roomNumber("502")
                    .activeRoom(0)
                    .availabilityStatus(0)
                    .roomType(savedRoomTypes.get(1))
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();

            Room room5 = Room.builder()
                    .roomID("HOT-E29B-001-1001")
                    .roomNumber("1001")
                    .activeRoom(0)
                    .availabilityStatus(0)
                    .roomType(savedRoomTypes.get(2))
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();

            Room room6 = Room.builder()
                    .roomID("HOT-E29B-001-1002")
                    .roomNumber("1002")
                    .activeRoom(0)
                    .availabilityStatus(0)
                    .roomType(savedRoomTypes.get(2))
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();

            // Property 2 Rooms (Bali Paradise Resort)
            Room room7 = Room.builder()
                    .roomID("VIL-E29B-002-101")
                    .roomNumber("101")
                    .activeRoom(0)
                    .availabilityStatus(0)
                    .roomType(savedRoomTypes.get(3))
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();

            Room room8 = Room.builder()
                    .roomID("VIL-E29B-002-102")
                    .roomNumber("102")
                    .activeRoom(0)
                    .availabilityStatus(0)
                    .roomType(savedRoomTypes.get(3))
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();

            Room room9 = Room.builder()
                    .roomID("VIL-E29B-002-301")
                    .roomNumber("301")
                    .activeRoom(0)
                    .availabilityStatus(0)
                    .roomType(savedRoomTypes.get(4))
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();

            Room room10 = Room.builder()
                    .roomID("VIL-E29B-002-302")
                    .roomNumber("302")
                    .activeRoom(0)
                    .availabilityStatus(0)
                    .roomType(savedRoomTypes.get(4))
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();

            Room room11 = Room.builder()
                    .roomID("VIL-E29B-002-303")
                    .roomNumber("303")
                    .activeRoom(0)
                    .availabilityStatus(0)
                    .roomType(savedRoomTypes.get(4))
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();

            // Property 3 Rooms (Yogyakarta Heritage Hotel)
            Room room12 = Room.builder()
                    .roomID("HOT-E29B-003-201")
                    .roomNumber("201")
                    .activeRoom(0)
                    .availabilityStatus(0)
                    .roomType(savedRoomTypes.get(5))
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();

            Room room13 = Room.builder()
                    .roomID("HOT-E29B-003-202")
                    .roomNumber("202")
                    .activeRoom(0)
                    .availabilityStatus(0)
                    .roomType(savedRoomTypes.get(5))
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();

            Room room14 = Room.builder()
                    .roomID("HOT-E29B-003-101")
                    .roomNumber("101")
                    .activeRoom(0)
                    .availabilityStatus(0)
                    .roomType(savedRoomTypes.get(6))
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();

            Room room15 = Room.builder()
                    .roomID("HOT-E29B-003-102")
                    .roomNumber("102")
                    .activeRoom(0)
                    .availabilityStatus(0)
                    .roomType(savedRoomTypes.get(6))
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();

            // Property 4 Rooms (Bandung Valley Apartment)
            Room room16 = Room.builder()
                    .roomID("APT-E29B-004-101")
                    .roomNumber("101")
                    .activeRoom(0)
                    .availabilityStatus(0)
                    .roomType(savedRoomTypes.get(7))
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();

            Room room17 = Room.builder()
                    .roomID("APT-E29B-004-102")
                    .roomNumber("102")
                    .activeRoom(0)
                    .availabilityStatus(0)
                    .roomType(savedRoomTypes.get(7))
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();

            Room room18 = Room.builder()
                    .roomID("APT-E29B-004-103")
                    .roomNumber("103")
                    .activeRoom(0)
                    .availabilityStatus(0)
                    .roomType(savedRoomTypes.get(7))
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();

            var savedRooms = roomRepository.saveAll(List.of(
                    room1, room2, room3, room4, room5, room6, 
                    room7, room8, room9, room10, room11, 
                    room12, room13, room14, room15, 
                    room16, room17, room18
            ));
            System.out.println("✅ Rooms created: 18");

            // ==================== CREATE BOOKINGS ====================
            UUID customerId1 = UUID.randomUUID();
            UUID customerId2 = UUID.randomUUID();

            AccommodationBooking booking1 = AccommodationBooking.builder()
                    .bookingID("BK001")
                    .checkInDate(LocalDate.of(2025, 11, 10).atStartOfDay())
                    .checkOutDate(LocalDate.of(2025, 11, 12).atStartOfDay())
                    .totalDays(2)
                    .totalPrice(1000000)
                    .status(1) // 1=Payment Confirmed
                    .customerID(customerId1)
                    .customerName("Budi Santoso")
                    .customerEmail("customer1@gmail.com")
                    .customerPhone("081234567890")
                    .isBreakfast(true)
                    .refund(0)
                    .extraPay(0)
                    .capacity(2)
                    .room(savedRooms.get(0))
                    .build();

            AccommodationBooking booking2 = AccommodationBooking.builder()
                    .bookingID("BK002")
                    .checkInDate(LocalDate.of(2025, 11, 15).atStartOfDay())
                    .checkOutDate(LocalDate.of(2025, 11, 18).atStartOfDay())
                    .totalDays(3)
                    .totalPrice(2250000)
                    .status(1) // 1=Payment Confirmed
                    .customerID(customerId2)
                    .customerName("Siti Nurhaliza")
                    .customerEmail("customer2@gmail.com")
                    .customerPhone("082345678901")
                    .isBreakfast(true)
                    .refund(0)
                    .extraPay(0)
                    .capacity(2)
                    .room(savedRooms.get(3))
                    .build();

            AccommodationBooking booking3 = AccommodationBooking.builder()
                    .bookingID("BK003")
                    .checkInDate(LocalDate.of(2025, 11, 20).atStartOfDay())
                    .checkOutDate(LocalDate.of(2025, 11, 23).atStartOfDay())
                    .totalDays(3)
                    .totalPrice(3600000)
                    .status(0) // 0=Waiting for Payment
                    .customerID(customerId1)
                    .customerName("Budi Santoso")
                    .customerEmail("customer1@gmail.com")
                    .customerPhone("081234567890")
                    .isBreakfast(false)
                    .refund(0)
                    .extraPay(0)
                    .capacity(4)
                    .room(savedRooms.get(4))
                    .build();

            AccommodationBooking booking4 = AccommodationBooking.builder()
                    .bookingID("BK004")
                    .checkInDate(LocalDate.of(2025, 11, 25).atStartOfDay())
                    .checkOutDate(LocalDate.of(2025, 11, 27).atStartOfDay())
                    .totalDays(2)
                    .totalPrice(2400000)
                    .status(4) // 1=Payment Confirmed
                    .customerID(customerId2)
                    .customerName("Siti Nurhaliza")
                    .customerEmail("customer2@gmail.com")
                    .customerPhone("082345678901")
                    .isBreakfast(true)
                    .refund(0)
                    .extraPay(0)
                    .capacity(3)
                    .room(savedRooms.get(7))
                    .build();

            AccommodationBooking booking5 = AccommodationBooking.builder()
                    .bookingID("BK005")
                    .checkInDate(LocalDate.of(2025, 12, 1).atStartOfDay())
                    .checkOutDate(LocalDate.of(2025, 12, 5).atStartOfDay())
                    .totalDays(4)
                    .totalPrice(3200000)
                    .status(4) // 0=Waiting for Payment
                    .customerID(customerId1)
                    .customerName("Budi Santoso")
                    .customerEmail("customer1@gmail.com")
                    .customerPhone("081234567890")
                    .isBreakfast(true)
                    .refund(0)
                    .extraPay(500000)
                    .capacity(2)
                    .room(savedRooms.get(12))
                    .build();

            AccommodationBooking booking6 = AccommodationBooking.builder()
                    .bookingID("BK006")
                    .checkInDate(LocalDate.of(2025, 12, 10).atStartOfDay())
                    .checkOutDate(LocalDate.of(2025, 12, 12).atStartOfDay())
                    .totalDays(2)
                    .totalPrice(1300000)
                    .status(2) // 2=Cancelled
                    .customerID(customerId2)
                    .customerName("Siti Nurhaliza")
                    .customerEmail("customer2@gmail.com")
                    .customerPhone("082345678901")
                    .isBreakfast(false)
                    .refund(200000)
                    .extraPay(0)
                    .capacity(3)
                    .room(savedRooms.get(9))
                    .build();

            bookingRepository.saveAll(List.of(booking1, booking2, booking3, booking4, booking5, booking6));
            System.out.println("✅ Bookings created: 6");

            System.out.println("\n========================================");
            System.out.println("✅ DUMMY DATA INITIALIZED SUCCESSFULLY!");
            System.out.println("========================================\n");
        };
    }
}