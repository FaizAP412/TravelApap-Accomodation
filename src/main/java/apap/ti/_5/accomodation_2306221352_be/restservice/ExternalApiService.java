package apap.ti._5.accomodation_2306221352_be.restservice;

import apap.ti._5.accomodation_2306221352_be.restdto.response.BaseResponseDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.external.BillCreateRequestDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.external.UserProfileDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.external.rental.RentalBookingDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.external.TourPackageDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.external.FlightBookingDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.external.InsurancePolicyDTO;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Service
public class ExternalApiService {

    @Autowired
    private RestTemplate restTemplate;

    @Value("${external.rental-app-url}") // Pastikan ini ada di application.properties
    private String rentalAppUrl;

    @Value("${external.tour-app-url}") // URL untuk tour-app
    private String tourAppUrl;

    @Value("${external.flight-app-url}") // URL untuk flight-app
    private String flightAppUrl;

    @Value("${external.insurance-app-url}") // URL untuk insurance-app
    private String insuranceAppUrl;

    @Value("${bill-service-be.app.apiKey}")
    private String apiKeyBill;

    private HttpHeaders createHeaders() {
        HttpHeaders headers = new HttpHeaders();
        
        // Ambil token dari request saat ini untuk diteruskan ke service teman
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            String authHeader = request.getHeader("Authorization");
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                headers.set("Authorization", authHeader);
            }
        }
        return headers;
    }

    public UserProfileDTO getUserProfile(String userId) {
        try {
            // Asumsi endpoint teman: /api/user/{id}
            String url = rentalAppUrl + "/api/user/" + userId;
            HttpEntity<?> entity = new HttpEntity<>(createHeaders());

            ResponseEntity<BaseResponseDTO<UserProfileDTO>> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                entity,
                new ParameterizedTypeReference<BaseResponseDTO<UserProfileDTO>>() {}
            );

            if (response.getBody() != null && response.getBody().getData() != null) {
                return response.getBody().getData();
            }
            return null;
        } catch (Exception e) {
            // Log error tapi jangan throw exception agar flow utama tidak crash total
            System.err.println("Gagal mengambil profil user " + userId + ": " + e.getMessage());
            return null; 
        }
    }

    public RentalBookingDTO getRentalBooking(String bookingId) {
        try {
            // Endpoint rental-app: /api/bookings/{id}
            String url = rentalAppUrl + "/api/bookings/" + bookingId;
            HttpEntity<?> entity = new HttpEntity<>(createHeaders());

            ResponseEntity<BaseResponseDTO<RentalBookingDTO>> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                entity,
                new ParameterizedTypeReference<BaseResponseDTO<RentalBookingDTO>>() {}
            );

            if (response.getBody() != null && response.getBody().getData() != null) {
                return response.getBody().getData();
            }
            return null;
        } catch (Exception e) {
            System.err.println("Gagal mengambil rental booking " + bookingId + ": " + e.getMessage());
            return null;
        }
    }

    public TourPackageDTO getTourPackage(String packageId) {
        try {
            // Endpoint tour-package-app: /api/package/{id}
            String url = tourAppUrl + "/api/package/" + packageId;
            HttpEntity<?> entity = new HttpEntity<>(createHeaders());

            ResponseEntity<BaseResponseDTO<TourPackageDTO>> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                entity,
                new ParameterizedTypeReference<BaseResponseDTO<TourPackageDTO>>() {}
            );

            if (response.getBody() != null && response.getBody().getData() != null) {
                return response.getBody().getData();
            }
            return null;
        } catch (Exception e) {
            System.err.println("Gagal mengambil package booking " + packageId + ": " + e.getMessage());
            return null;
        }
    }

    public FlightBookingDTO getFlightBooking(String bookingId) {
        try {
            // Endpoint flight-app: /api/bookings/{id}
            // Flight-app returns BookingDetailDTO directly (not wrapped in BaseResponseDTO)
            String url = flightAppUrl + "/api/bookings/" + bookingId;
            HttpEntity<?> entity = new HttpEntity<>(createHeaders());

            ResponseEntity<FlightBookingDTO> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                entity,
                FlightBookingDTO.class
            );

            return response.getBody();
        } catch (Exception e) {
            System.err.println("Gagal mengambil flight booking " + bookingId + ": " + e.getMessage());
            return null;
        }
    }

    public boolean checkRentalBookingExists(String bookingId) {
        try {
            RentalBookingDTO booking = getRentalBooking(bookingId);
            return booking != null;
        } catch (Exception e) {
            System.err.println("Error checking rental booking existence: " + e.getMessage());
            return false;
        }
    }

    public boolean checkTourPackageExists(String packageId) {
        try {
            TourPackageDTO tourPackage = getTourPackage(packageId);
            return tourPackage != null;
        } catch (Exception e) {
            System.err.println("Error checking tour package existence: " + e.getMessage());
            return false;
        }
    }

    public boolean checkFlightBookingExists(String bookingId) {
        try {
            FlightBookingDTO booking = getFlightBooking(bookingId);
            return booking != null;
        } catch (Exception e) {
            System.err.println("Error checking flight booking existence: " + e.getMessage());
            return false;
        }
    }

    public InsurancePolicyDTO getInsurancePolicy(String policyId) {
        try {
            // Endpoint insurance-app: /api/policies/{id}
            // Returns BaseResponse<PolicyDTO>
            String url = insuranceAppUrl + "/api/policies/" + policyId;
            HttpEntity<?> entity = new HttpEntity<>(createHeaders());

            ResponseEntity<BaseResponseDTO<InsurancePolicyDTO>> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                entity,
                new ParameterizedTypeReference<BaseResponseDTO<InsurancePolicyDTO>>() {}
            );

            if (response.getBody() != null && response.getBody().getData() != null) {
                return response.getBody().getData();
            }
            return null;
        } catch (Exception e) {
            System.err.println("Gagal mengambil insurance policy " + policyId + ": " + e.getMessage());
            return null;
        }
    }

    public boolean checkInsurancePolicyExists(String policyId) {
        try {
            InsurancePolicyDTO policy = getInsurancePolicy(policyId);
            return policy != null;
        } catch (Exception e) {
            System.err.println("Error checking insurance policy existence: " + e.getMessage());
            return false;
        }
    }

    /**
     * Create a bill in the Bill Service for accommodation bookings.
     * 
     * @param customerId Customer UUID
     * @param bookingId Booking ID as service reference
     * @param amount Total price
     * @param propertyName Property name for description
     */
    public void createBill(String customerId, String bookingId, Long amount, String propertyName) {
        String url = flightAppUrl + "/api/bill/create";

        // 1. Buat Body Request
        BillCreateRequestDTO request = new BillCreateRequestDTO();
        request.setCustomerId(customerId);
        request.setServiceName("Accommodation");
        request.setServiceReferenceId(bookingId);
        request.setDescription("Payment for Accommodation: " + propertyName);
        request.setAmount(amount);

        // 2. Buat Header (PENTING: Masukkan API KEY)
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("API-KEY", apiKeyBill);

        HttpEntity<BillCreateRequestDTO> entity = new HttpEntity<>(request, headers);

        // 3. Kirim Request
        try {
            restTemplate.postForEntity(url, entity, Object.class);
            System.out.println("✅ Bill created successfully for booking: " + bookingId);
        } catch (Exception e) {
            // Log error dan lempar exception agar transaksi di BookingServiceImpl rollback
            System.err.println("❌ Gagal membuat Bill: " + e.getMessage());
            throw new RuntimeException("Gagal membuat Bill: " + e.getMessage());
        }
    }
}