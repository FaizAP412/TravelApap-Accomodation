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

/**
 * Service class for integrating with external microservices.
 * <p>
 * Provides methods to communicate with other services in the ecosystem:
 * </p>
 * <ul>
 *   <li><b>Rental App</b> - Vehicle rental bookings and user profiles</li>
 *   <li><b>Tour App</b> - Tour package information</li>
 *   <li><b>Flight App</b> - Flight bookings and Bill service</li>
 *   <li><b>Insurance App</b> - Insurance policy management</li>
 * </ul>
 * 
 * <h2>Authentication:</h2>
 * <p>
 * JWT tokens are forwarded from incoming requests to outgoing calls
 * to maintain authentication context across services.
 * </p>
 * 
 * <h2>Bill Service Integration:</h2>
 * <p>
 * When creating accommodation bookings, this service automatically
 * creates a bill in the Bill Service via API key authentication.
 * </p>
 * 
 * @author APAP Team 5
 * @version 1.0.0
 */
@Service
public class ExternalApiService {

    @Autowired
    private RestTemplate restTemplate;

    /** Base URL for Rental App service */
    @Value("${external.rental-app-url}")
    private String rentalAppUrl;

    /** Base URL for Tour App service */
    @Value("${external.tour-app-url}")
    private String tourAppUrl;

    /** Base URL for Flight App service */
    @Value("${external.flight-app-url}")
    private String flightAppUrl;

    /** Base URL for Insurance App service */
    @Value("${external.insurance-app-url}")
    private String insuranceAppUrl;

    /** API Key for Bill Service authentication */
    @Value("${bill-service-be.app.apiKey}")
    private String apiKeyBill;

    /**
     * Creates HTTP headers with JWT token from the current request.
     * <p>
     * Extracts the Authorization header from the incoming request
     * and forwards it to external service calls.
     * </p>
     * 
     * @return HttpHeaders with Authorization token if available
     */
    private HttpHeaders createHeaders() {
        HttpHeaders headers = new HttpHeaders();
        
        // Get token from current request to forward to external services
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

    /**
     * Retrieves user profile from Rental App service.
     * 
     * @param userId the user UUID to look up
     * @return user profile data, or null if not found or error occurs
     */
    public UserProfileDTO getUserProfile(String userId) {
        try {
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
            System.err.println("Gagal mengambil profil user " + userId + ": " + e.getMessage());
            return null; 
        }
    }

    /**
     * Retrieves rental booking details from Rental App service.
     * 
     * @param bookingId the rental booking UUID
     * @return rental booking data, or null if not found or error occurs
     */
    public RentalBookingDTO getRentalBooking(String bookingId) {
        try {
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

    /**
     * Retrieves tour package details from Tour App service.
     * 
     * @param packageId the tour package UUID
     * @return tour package data, or null if not found or error occurs
     */
    public TourPackageDTO getTourPackage(String packageId) {
        try {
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

    /**
     * Retrieves flight booking details from Flight App service.
     * <p>
     * Note: Flight App returns BookingDetailDTO directly (not wrapped in BaseResponseDTO).
     * </p>
     * 
     * @param bookingId the flight booking UUID
     * @return flight booking data, or null if not found or error occurs
     */
    public FlightBookingDTO getFlightBooking(String bookingId) {
        try {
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

    /**
     * Checks if a rental booking exists in the Rental App service.
     * 
     * @param bookingId the rental booking UUID to check
     * @return true if booking exists, false otherwise
     */
    public boolean checkRentalBookingExists(String bookingId) {
        try {
            RentalBookingDTO booking = getRentalBooking(bookingId);
            return booking != null;
        } catch (Exception e) {
            System.err.println("Error checking rental booking existence: " + e.getMessage());
            return false;
        }
    }

    /**
     * Checks if a tour package exists in the Tour App service.
     * 
     * @param packageId the tour package UUID to check
     * @return true if package exists, false otherwise
     */
    public boolean checkTourPackageExists(String packageId) {
        try {
            TourPackageDTO tourPackage = getTourPackage(packageId);
            return tourPackage != null;
        } catch (Exception e) {
            System.err.println("Error checking tour package existence: " + e.getMessage());
            return false;
        }
    }

    /**
     * Checks if a flight booking exists in the Flight App service.
     * 
     * @param bookingId the flight booking UUID to check
     * @return true if booking exists, false otherwise
     */
    public boolean checkFlightBookingExists(String bookingId) {
        try {
            FlightBookingDTO booking = getFlightBooking(bookingId);
            return booking != null;
        } catch (Exception e) {
            System.err.println("Error checking flight booking existence: " + e.getMessage());
            return false;
        }
    }

    /**
     * Retrieves insurance policy details from Insurance App service.
     * 
     * @param policyId the insurance policy UUID
     * @return insurance policy data, or null if not found or error occurs
     */
    public InsurancePolicyDTO getInsurancePolicy(String policyId) {
        try {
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

    /**
     * Checks if an insurance policy exists in the Insurance App service.
     * 
     * @param policyId the insurance policy UUID to check
     * @return true if policy exists, false otherwise
     */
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
     * Creates a bill in the Bill Service for accommodation bookings.
     * <p>
     * This method is called when a new accommodation booking is created.
     * Uses API key authentication (not JWT) for service-to-service communication.
     * </p>
     * 
     * @param customerId Customer UUID
     * @param bookingId Booking ID as service reference
     * @param amount Total price in IDR
     * @param propertyName Property name for description
     * @throws RuntimeException if bill creation fails (triggers transaction rollback)
     */
    public void createBill(String customerId, String bookingId, Long amount, String propertyName) {
        String url = flightAppUrl + "/api/bill/create";

        // 1. Create request body
        BillCreateRequestDTO request = new BillCreateRequestDTO();
        request.setCustomerId(customerId);
        request.setServiceName("Accommodation");
        request.setServiceReferenceId(bookingId);
        request.setDescription("Payment for Accommodation: " + propertyName);
        request.setAmount(amount);

        // 2. Create headers with API Key
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("API-KEY", apiKeyBill);

        HttpEntity<BillCreateRequestDTO> entity = new HttpEntity<>(request, headers);

        // 3. Send request
        try {
            restTemplate.postForEntity(url, entity, Object.class);
            System.out.println("✅ Bill created successfully for booking: " + bookingId);
        } catch (Exception e) {
            System.err.println("❌ Gagal membuat Bill: " + e.getMessage());
            throw new RuntimeException("Gagal membuat Bill: " + e.getMessage());
        }
    }
}