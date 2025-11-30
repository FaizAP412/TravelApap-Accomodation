package apap.ti._5.accomodation_2306221352_be.restservice;

import apap.ti._5.accomodation_2306221352_be.restdto.response.BaseResponseDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.external.UserProfileDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.external.rental.RentalBookingDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.external.TourPackageDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.external.FlightBookingDTO;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("External API Service Tests")
@SuppressWarnings("unchecked")
class ExternalApiServiceTest {

    @Mock
    private RestTemplate restTemplate;

    @Mock
    private HttpServletRequest request;

    @InjectMocks
    private ExternalApiService externalApiService;

    private String rentalAppUrl;
    private String tourAppUrl;
    private String flightAppUrl;

    @BeforeEach
    void setUp() {
        rentalAppUrl = "http://localhost:8081";
        tourAppUrl = "http://localhost:8082";
        flightAppUrl = "http://localhost:8083";

        // Set the @Value fields using ReflectionTestUtils
        ReflectionTestUtils.setField(externalApiService, "rentalAppUrl", rentalAppUrl);
        ReflectionTestUtils.setField(externalApiService, "tourAppUrl", tourAppUrl);
        ReflectionTestUtils.setField(externalApiService, "flightAppUrl", flightAppUrl);

        // Setup mock request context
        ServletRequestAttributes attributes = mock(ServletRequestAttributes.class);
        when(attributes.getRequest()).thenReturn(request);
        RequestContextHolder.setRequestAttributes(attributes);
    }

    // ==================== getUserProfile Tests ====================

    @Test
    @DisplayName("Should get user profile successfully")
    void testGetUserProfile_Success() {
        // Arrange
        String userId = UUID.randomUUID().toString();
        UserProfileDTO userProfile = new UserProfileDTO();
        userProfile.setId(UUID.fromString(userId));
        userProfile.setName("John Doe");
        userProfile.setEmail("john@example.com");
        userProfile.setUsername("johndoe");

        BaseResponseDTO<UserProfileDTO> responseDTO = new BaseResponseDTO<>();
        responseDTO.setStatus(200);
        responseDTO.setMessage("Success");
        responseDTO.setData(userProfile);

        ResponseEntity<BaseResponseDTO<UserProfileDTO>> responseEntity = 
            new ResponseEntity<>(responseDTO, HttpStatus.OK);

        when(request.getHeader("Authorization")).thenReturn("Bearer test-token");
        when(restTemplate.exchange(
            eq(rentalAppUrl + "/api/user/" + userId),
            eq(HttpMethod.GET),
            any(HttpEntity.class),
            any(ParameterizedTypeReference.class)
        )).thenReturn(responseEntity);

        // Act
        UserProfileDTO result = externalApiService.getUserProfile(userId);

        // Assert
        assertNotNull(result);
        assertEquals(UUID.fromString(userId), result.getId());
        assertEquals("John Doe", result.getName());
        verify(restTemplate, times(1)).exchange(
            anyString(), eq(HttpMethod.GET), any(HttpEntity.class), any(ParameterizedTypeReference.class));
    }

    @Test
    @DisplayName("Should return null when user profile not found")
    void testGetUserProfile_NotFound() {
        // Arrange
        String userId = UUID.randomUUID().toString();

        BaseResponseDTO<UserProfileDTO> responseDTO = new BaseResponseDTO<>();
        responseDTO.setStatus(404);
        responseDTO.setMessage("Not found");
        responseDTO.setData(null);

        ResponseEntity<BaseResponseDTO<UserProfileDTO>> responseEntity = 
            new ResponseEntity<>(responseDTO, HttpStatus.OK);

        when(request.getHeader("Authorization")).thenReturn("Bearer test-token");
        when(restTemplate.exchange(
            anyString(), eq(HttpMethod.GET), any(HttpEntity.class), any(ParameterizedTypeReference.class)
        )).thenReturn(responseEntity);

        // Act
        UserProfileDTO result = externalApiService.getUserProfile(userId);

        // Assert
        assertNull(result);
    }

    @Test
    @DisplayName("Should return null when exception occurs getting user profile")
    void testGetUserProfile_Exception() {
        // Arrange
        String userId = UUID.randomUUID().toString();

        when(request.getHeader("Authorization")).thenReturn("Bearer test-token");
        when(restTemplate.exchange(
            anyString(), eq(HttpMethod.GET), any(HttpEntity.class), any(ParameterizedTypeReference.class)
        )).thenThrow(new RestClientException("Connection refused"));

        // Act
        UserProfileDTO result = externalApiService.getUserProfile(userId);

        // Assert
        assertNull(result);
    }

    @Test
    @DisplayName("Should handle null response body when getting user profile")
    void testGetUserProfile_NullResponseBody() {
        // Arrange
        String userId = UUID.randomUUID().toString();

        ResponseEntity<BaseResponseDTO<UserProfileDTO>> responseEntity = 
            new ResponseEntity<>(null, HttpStatus.OK);

        when(request.getHeader("Authorization")).thenReturn("Bearer test-token");
        when(restTemplate.exchange(
            anyString(), eq(HttpMethod.GET), any(HttpEntity.class), any(ParameterizedTypeReference.class)
        )).thenReturn(responseEntity);

        // Act
        UserProfileDTO result = externalApiService.getUserProfile(userId);

        // Assert
        assertNull(result);
    }

    // ==================== getRentalBooking Tests ====================

    @Test
    @DisplayName("Should get rental booking successfully")
    void testGetRentalBooking_Success() {
        // Arrange
        String bookingId = UUID.randomUUID().toString();
        RentalBookingDTO rentalBooking = RentalBookingDTO.builder()
                .id(bookingId)
                .totalPrice(500000)
                .build();

        BaseResponseDTO<RentalBookingDTO> responseDTO = new BaseResponseDTO<>();
        responseDTO.setStatus(200);
        responseDTO.setMessage("Success");
        responseDTO.setData(rentalBooking);

        ResponseEntity<BaseResponseDTO<RentalBookingDTO>> responseEntity = 
            new ResponseEntity<>(responseDTO, HttpStatus.OK);

        when(request.getHeader("Authorization")).thenReturn("Bearer test-token");
        when(restTemplate.exchange(
            eq(rentalAppUrl + "/api/bookings/" + bookingId),
            eq(HttpMethod.GET),
            any(HttpEntity.class),
            any(ParameterizedTypeReference.class)
        )).thenReturn(responseEntity);

        // Act
        RentalBookingDTO result = externalApiService.getRentalBooking(bookingId);

        // Assert
        assertNotNull(result);
        assertEquals(bookingId, result.getId());
        assertEquals(500000, result.getTotalPrice());
    }

    @Test
    @DisplayName("Should return null when rental booking not found")
    void testGetRentalBooking_NotFound() {
        // Arrange
        String bookingId = UUID.randomUUID().toString();

        BaseResponseDTO<RentalBookingDTO> responseDTO = new BaseResponseDTO<>();
        responseDTO.setStatus(404);
        responseDTO.setData(null);

        ResponseEntity<BaseResponseDTO<RentalBookingDTO>> responseEntity = 
            new ResponseEntity<>(responseDTO, HttpStatus.OK);

        when(request.getHeader("Authorization")).thenReturn("Bearer test-token");
        when(restTemplate.exchange(
            anyString(), eq(HttpMethod.GET), any(HttpEntity.class), any(ParameterizedTypeReference.class)
        )).thenReturn(responseEntity);

        // Act
        RentalBookingDTO result = externalApiService.getRentalBooking(bookingId);

        // Assert
        assertNull(result);
    }

    @Test
    @DisplayName("Should return null when exception occurs getting rental booking")
    void testGetRentalBooking_Exception() {
        // Arrange
        String bookingId = UUID.randomUUID().toString();

        when(request.getHeader("Authorization")).thenReturn("Bearer test-token");
        when(restTemplate.exchange(
            anyString(), eq(HttpMethod.GET), any(HttpEntity.class), any(ParameterizedTypeReference.class)
        )).thenThrow(new RestClientException("Service unavailable"));

        // Act
        RentalBookingDTO result = externalApiService.getRentalBooking(bookingId);

        // Assert
        assertNull(result);
    }

    // ==================== getTourPackage Tests ====================

    @Test
    @DisplayName("Should get tour package successfully")
    void testGetTourPackage_Success() {
        // Arrange
        String packageId = UUID.randomUUID().toString();
        TourPackageDTO tourPackage = TourPackageDTO.builder()
                .id(packageId)
                .packageName("Bali Adventure")
                .price(2500000L)
                .build();

        BaseResponseDTO<TourPackageDTO> responseDTO = new BaseResponseDTO<>();
        responseDTO.setStatus(200);
        responseDTO.setMessage("Success");
        responseDTO.setData(tourPackage);

        ResponseEntity<BaseResponseDTO<TourPackageDTO>> responseEntity = 
            new ResponseEntity<>(responseDTO, HttpStatus.OK);

        when(request.getHeader("Authorization")).thenReturn("Bearer test-token");
        when(restTemplate.exchange(
            eq(tourAppUrl + "/api/package/" + packageId),
            eq(HttpMethod.GET),
            any(HttpEntity.class),
            any(ParameterizedTypeReference.class)
        )).thenReturn(responseEntity);

        // Act
        TourPackageDTO result = externalApiService.getTourPackage(packageId);

        // Assert
        assertNotNull(result);
        assertEquals(packageId, result.getId());
        assertEquals("Bali Adventure", result.getPackageName());
    }

    @Test
    @DisplayName("Should return null when tour package not found")
    void testGetTourPackage_NotFound() {
        // Arrange
        String packageId = UUID.randomUUID().toString();

        BaseResponseDTO<TourPackageDTO> responseDTO = new BaseResponseDTO<>();
        responseDTO.setStatus(404);
        responseDTO.setData(null);

        ResponseEntity<BaseResponseDTO<TourPackageDTO>> responseEntity = 
            new ResponseEntity<>(responseDTO, HttpStatus.OK);

        when(request.getHeader("Authorization")).thenReturn("Bearer test-token");
        when(restTemplate.exchange(
            anyString(), eq(HttpMethod.GET), any(HttpEntity.class), any(ParameterizedTypeReference.class)
        )).thenReturn(responseEntity);

        // Act
        TourPackageDTO result = externalApiService.getTourPackage(packageId);

        // Assert
        assertNull(result);
    }

    @Test
    @DisplayName("Should return null when exception occurs getting tour package")
    void testGetTourPackage_Exception() {
        // Arrange
        String packageId = UUID.randomUUID().toString();

        when(request.getHeader("Authorization")).thenReturn("Bearer test-token");
        when(restTemplate.exchange(
            anyString(), eq(HttpMethod.GET), any(HttpEntity.class), any(ParameterizedTypeReference.class)
        )).thenThrow(new RestClientException("Timeout"));

        // Act
        TourPackageDTO result = externalApiService.getTourPackage(packageId);

        // Assert
        assertNull(result);
    }

    // ==================== getFlightBooking Tests ====================

    @Test
    @DisplayName("Should get flight booking successfully")
    void testGetFlightBooking_Success() {
        // Arrange
        String bookingId = UUID.randomUUID().toString();
        
        // Create nested FlightDTO with airline info
        FlightBookingDTO.AirlineDTO airline = new FlightBookingDTO.AirlineDTO();
        airline.setId("airline-1");
        airline.setName("Garuda Indonesia");
        
        FlightBookingDTO.FlightDTO flight = new FlightBookingDTO.FlightDTO();
        flight.setId("flight-1");
        flight.setOriginAirportCode("CGK");
        flight.setDestinationAirportCode("DPS");
        flight.setAirline(airline);
        
        FlightBookingDTO flightBooking = FlightBookingDTO.builder()
                .id(bookingId)
                .contactEmail("test@example.com")
                .passengerCount(2)
                .status(1)
                .totalPrice(new java.math.BigDecimal("1500000"))
                .flight(flight)
                .build();

        // Flight-app returns FlightBookingDTO directly (not wrapped in BaseResponseDTO)
        ResponseEntity<FlightBookingDTO> responseEntity = 
            new ResponseEntity<>(flightBooking, HttpStatus.OK);

        when(request.getHeader("Authorization")).thenReturn("Bearer test-token");
        when(restTemplate.exchange(
            eq(flightAppUrl + "/api/bookings/" + bookingId),
            eq(HttpMethod.GET),
            any(HttpEntity.class),
            eq(FlightBookingDTO.class)
        )).thenReturn(responseEntity);

        // Act
        FlightBookingDTO result = externalApiService.getFlightBooking(bookingId);

        // Assert
        assertNotNull(result);
        assertEquals(bookingId, result.getId());
        assertEquals(bookingId, result.getBookingId()); // helper method
        assertEquals("Garuda Indonesia", result.getAirlineName());
        assertEquals("CGK → DPS", result.getFlightRoute());
    }

    @Test
    @DisplayName("Should return null when flight booking not found")
    void testGetFlightBooking_NotFound() {
        // Arrange
        String bookingId = UUID.randomUUID().toString();

        // Flight-app returns null body when not found
        ResponseEntity<FlightBookingDTO> responseEntity = 
            new ResponseEntity<>(null, HttpStatus.OK);

        when(request.getHeader("Authorization")).thenReturn("Bearer test-token");
        when(restTemplate.exchange(
            anyString(), eq(HttpMethod.GET), any(HttpEntity.class), eq(FlightBookingDTO.class)
        )).thenReturn(responseEntity);

        // Act
        FlightBookingDTO result = externalApiService.getFlightBooking(bookingId);

        // Assert
        assertNull(result);
    }

    @Test
    @DisplayName("Should return null when exception occurs getting flight booking")
    void testGetFlightBooking_Exception() {
        // Arrange
        String bookingId = UUID.randomUUID().toString();

        when(request.getHeader("Authorization")).thenReturn("Bearer test-token");
        when(restTemplate.exchange(
            anyString(), eq(HttpMethod.GET), any(HttpEntity.class), eq(FlightBookingDTO.class)
        )).thenThrow(new RestClientException("Network error"));

        // Act
        FlightBookingDTO result = externalApiService.getFlightBooking(bookingId);

        // Assert
        assertNull(result);
    }

    // ==================== checkRentalBookingExists Tests ====================

    @Test
    @DisplayName("Should return true when rental booking exists")
    void testCheckRentalBookingExists_True() {
        // Arrange
        String bookingId = UUID.randomUUID().toString();
        RentalBookingDTO rentalBooking = RentalBookingDTO.builder()
                .id(bookingId)
                .build();

        BaseResponseDTO<RentalBookingDTO> responseDTO = new BaseResponseDTO<>();
        responseDTO.setStatus(200);
        responseDTO.setData(rentalBooking);

        ResponseEntity<BaseResponseDTO<RentalBookingDTO>> responseEntity = 
            new ResponseEntity<>(responseDTO, HttpStatus.OK);

        when(request.getHeader("Authorization")).thenReturn("Bearer test-token");
        when(restTemplate.exchange(
            anyString(), eq(HttpMethod.GET), any(HttpEntity.class), any(ParameterizedTypeReference.class)
        )).thenReturn(responseEntity);

        // Act
        boolean result = externalApiService.checkRentalBookingExists(bookingId);

        // Assert
        assertTrue(result);
    }

    @Test
    @DisplayName("Should return false when rental booking does not exist")
    void testCheckRentalBookingExists_False() {
        // Arrange
        String bookingId = UUID.randomUUID().toString();

        BaseResponseDTO<RentalBookingDTO> responseDTO = new BaseResponseDTO<>();
        responseDTO.setStatus(404);
        responseDTO.setData(null);

        ResponseEntity<BaseResponseDTO<RentalBookingDTO>> responseEntity = 
            new ResponseEntity<>(responseDTO, HttpStatus.OK);

        when(request.getHeader("Authorization")).thenReturn("Bearer test-token");
        when(restTemplate.exchange(
            anyString(), eq(HttpMethod.GET), any(HttpEntity.class), any(ParameterizedTypeReference.class)
        )).thenReturn(responseEntity);

        // Act
        boolean result = externalApiService.checkRentalBookingExists(bookingId);

        // Assert
        assertFalse(result);
    }

    @Test
    @DisplayName("Should return false when exception occurs checking rental booking")
    void testCheckRentalBookingExists_Exception() {
        // Arrange
        String bookingId = UUID.randomUUID().toString();

        when(request.getHeader("Authorization")).thenReturn("Bearer test-token");
        when(restTemplate.exchange(
            anyString(), eq(HttpMethod.GET), any(HttpEntity.class), any(ParameterizedTypeReference.class)
        )).thenThrow(new RestClientException("Error"));

        // Act
        boolean result = externalApiService.checkRentalBookingExists(bookingId);

        // Assert
        assertFalse(result);
    }

    // ==================== checkTourPackageExists Tests ====================

    @Test
    @DisplayName("Should return true when tour package exists")
    void testCheckTourPackageExists_True() {
        // Arrange
        String packageId = UUID.randomUUID().toString();
        TourPackageDTO tourPackage = TourPackageDTO.builder()
                .id(packageId)
                .build();

        BaseResponseDTO<TourPackageDTO> responseDTO = new BaseResponseDTO<>();
        responseDTO.setStatus(200);
        responseDTO.setData(tourPackage);

        ResponseEntity<BaseResponseDTO<TourPackageDTO>> responseEntity = 
            new ResponseEntity<>(responseDTO, HttpStatus.OK);

        when(request.getHeader("Authorization")).thenReturn("Bearer test-token");
        when(restTemplate.exchange(
            anyString(), eq(HttpMethod.GET), any(HttpEntity.class), any(ParameterizedTypeReference.class)
        )).thenReturn(responseEntity);

        // Act
        boolean result = externalApiService.checkTourPackageExists(packageId);

        // Assert
        assertTrue(result);
    }

    @Test
    @DisplayName("Should return false when tour package does not exist")
    void testCheckTourPackageExists_False() {
        // Arrange
        String packageId = UUID.randomUUID().toString();

        BaseResponseDTO<TourPackageDTO> responseDTO = new BaseResponseDTO<>();
        responseDTO.setStatus(404);
        responseDTO.setData(null);

        ResponseEntity<BaseResponseDTO<TourPackageDTO>> responseEntity = 
            new ResponseEntity<>(responseDTO, HttpStatus.OK);

        when(request.getHeader("Authorization")).thenReturn("Bearer test-token");
        when(restTemplate.exchange(
            anyString(), eq(HttpMethod.GET), any(HttpEntity.class), any(ParameterizedTypeReference.class)
        )).thenReturn(responseEntity);

        // Act
        boolean result = externalApiService.checkTourPackageExists(packageId);

        // Assert
        assertFalse(result);
    }

    @Test
    @DisplayName("Should return false when exception occurs checking tour package")
    void testCheckTourPackageExists_Exception() {
        // Arrange
        String packageId = UUID.randomUUID().toString();

        when(request.getHeader("Authorization")).thenReturn("Bearer test-token");
        when(restTemplate.exchange(
            anyString(), eq(HttpMethod.GET), any(HttpEntity.class), any(ParameterizedTypeReference.class)
        )).thenThrow(new RestClientException("Error"));

        // Act
        boolean result = externalApiService.checkTourPackageExists(packageId);

        // Assert
        assertFalse(result);
    }

    // ==================== checkFlightBookingExists Tests ====================

    @Test
    @DisplayName("Should return true when flight booking exists")
    void testCheckFlightBookingExists_True() {
        // Arrange
        String bookingId = UUID.randomUUID().toString();
        FlightBookingDTO flightBooking = FlightBookingDTO.builder()
                .id(bookingId)
                .status(1)
                .build();

        // Flight-app returns FlightBookingDTO directly
        ResponseEntity<FlightBookingDTO> responseEntity = 
            new ResponseEntity<>(flightBooking, HttpStatus.OK);

        when(request.getHeader("Authorization")).thenReturn("Bearer test-token");
        when(restTemplate.exchange(
            anyString(), eq(HttpMethod.GET), any(HttpEntity.class), eq(FlightBookingDTO.class)
        )).thenReturn(responseEntity);

        // Act
        boolean result = externalApiService.checkFlightBookingExists(bookingId);

        // Assert
        assertTrue(result);
    }

    @Test
    @DisplayName("Should return false when flight booking does not exist")
    void testCheckFlightBookingExists_False() {
        // Arrange
        String bookingId = UUID.randomUUID().toString();

        // Flight-app returns null body when not found
        ResponseEntity<FlightBookingDTO> responseEntity = 
            new ResponseEntity<>(null, HttpStatus.OK);

        when(request.getHeader("Authorization")).thenReturn("Bearer test-token");
        when(restTemplate.exchange(
            anyString(), eq(HttpMethod.GET), any(HttpEntity.class), eq(FlightBookingDTO.class)
        )).thenReturn(responseEntity);

        // Act
        boolean result = externalApiService.checkFlightBookingExists(bookingId);

        // Assert
        assertFalse(result);
    }

    @Test
    @DisplayName("Should return false when exception occurs checking flight booking")
    void testCheckFlightBookingExists_Exception() {
        // Arrange
        String bookingId = UUID.randomUUID().toString();

        when(request.getHeader("Authorization")).thenReturn("Bearer test-token");
        when(restTemplate.exchange(
            anyString(), eq(HttpMethod.GET), any(HttpEntity.class), eq(FlightBookingDTO.class)
        )).thenThrow(new RestClientException("Error"));

        // Act
        boolean result = externalApiService.checkFlightBookingExists(bookingId);

        // Assert
        assertFalse(result);
    }

    // ==================== Header Tests ====================

    @Test
    @DisplayName("Should create headers without authorization when no token present")
    void testCreateHeaders_NoToken() {
        // Arrange
        String userId = UUID.randomUUID().toString();

        BaseResponseDTO<UserProfileDTO> responseDTO = new BaseResponseDTO<>();
        responseDTO.setStatus(200);
        responseDTO.setData(null);

        ResponseEntity<BaseResponseDTO<UserProfileDTO>> responseEntity = 
            new ResponseEntity<>(responseDTO, HttpStatus.OK);

        when(request.getHeader("Authorization")).thenReturn(null);
        when(restTemplate.exchange(
            anyString(), eq(HttpMethod.GET), any(HttpEntity.class), any(ParameterizedTypeReference.class)
        )).thenReturn(responseEntity);

        // Act
        UserProfileDTO result = externalApiService.getUserProfile(userId);

        // Assert
        assertNull(result);
        verify(restTemplate).exchange(
            anyString(), eq(HttpMethod.GET), any(HttpEntity.class), any(ParameterizedTypeReference.class));
    }

    @Test
    @DisplayName("Should handle invalid authorization header format")
    void testCreateHeaders_InvalidAuthFormat() {
        // Arrange
        String userId = UUID.randomUUID().toString();

        BaseResponseDTO<UserProfileDTO> responseDTO = new BaseResponseDTO<>();
        responseDTO.setStatus(200);
        responseDTO.setData(null);

        ResponseEntity<BaseResponseDTO<UserProfileDTO>> responseEntity = 
            new ResponseEntity<>(responseDTO, HttpStatus.OK);

        // Authorization header without "Bearer " prefix
        when(request.getHeader("Authorization")).thenReturn("InvalidToken");
        when(restTemplate.exchange(
            anyString(), eq(HttpMethod.GET), any(HttpEntity.class), any(ParameterizedTypeReference.class)
        )).thenReturn(responseEntity);

        // Act
        UserProfileDTO result = externalApiService.getUserProfile(userId);

        // Assert
        assertNull(result);
    }

    @Test
    @DisplayName("Should handle null request attributes")
    void testCreateHeaders_NullRequestAttributes() {
        // Arrange
        String userId = UUID.randomUUID().toString();

        // Set request attributes to null - this will cause createHeaders() to not set Authorization
        RequestContextHolder.setRequestAttributes(null);

        BaseResponseDTO<UserProfileDTO> responseDTO = new BaseResponseDTO<>();
        responseDTO.setStatus(200);
        responseDTO.setData(null);

        ResponseEntity<BaseResponseDTO<UserProfileDTO>> responseEntity = 
            new ResponseEntity<>(responseDTO, HttpStatus.OK);

        // Note: We don't mock request.getHeader here since RequestContextHolder will return null
        when(restTemplate.exchange(
            anyString(), eq(HttpMethod.GET), any(HttpEntity.class), any(ParameterizedTypeReference.class)
        )).thenReturn(responseEntity);

        // Act
        UserProfileDTO result = externalApiService.getUserProfile(userId);

        // Assert
        assertNull(result);
    }
}
