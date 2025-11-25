package apap.ti._5.accomodation_2306221352_be.restservice;

import apap.ti._5.accomodation_2306221352_be.restdto.external.BaseResponseDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.external.EndUserDTO;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.List;
import java.util.UUID;

@Service
public class ExternalApiService {

    @Autowired
    private RestTemplate restTemplate;

    @Value("${external.rental-app-url:http://localhost:8080}")
    private String rentalAppUrl;

    /**
     * Create HTTP headers with Authorization token from current request context
     */
    private HttpHeaders createHeaders() {
        HttpHeaders headers = new HttpHeaders();

        // Get token from current HTTP request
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
     * Create headers without authentication (for initialization/seeding)
     */
    private HttpHeaders createHeadersWithoutAuth() {
        return new HttpHeaders();
    }

    /**
     * Get user by ID from rental-app
     */
    public EndUserDTO getUserById(UUID userId) {
        try {
            String url = rentalAppUrl + "/api/user/" + userId;
            HttpEntity<?> entity = new HttpEntity<>(createHeadersWithoutAuth());

            ResponseEntity<BaseResponseDTO<EndUserDTO>> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                entity,
                new ParameterizedTypeReference<BaseResponseDTO<EndUserDTO>>() {}
            );

            if (response.getBody() != null && response.getBody().getData() != null) {
                return response.getBody().getData();
            }

            System.err.println("⚠️  User response body is null for userId: " + userId);
            return null;
        } catch (Exception e) {
            System.err.println("❌ Error fetching user from rental-app for userId " + userId + ": " + e.getMessage());
            return null;
        }
    }

    /**
     * Get all users with specific role from rental-app
     */
    public List<EndUserDTO> getUsersByRole(String roleName) {
        try {
            String url = rentalAppUrl + "/api/user?role=" + roleName;
            HttpEntity<?> entity = new HttpEntity<>(createHeadersWithoutAuth());

            ResponseEntity<BaseResponseDTO<List<EndUserDTO>>> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                entity,
                new ParameterizedTypeReference<BaseResponseDTO<List<EndUserDTO>>>() {}
            );

            if (response.getBody() != null && response.getBody().getData() != null) {
                return response.getBody().getData();
            }

            System.err.println("⚠️  Users response body is null for role: " + roleName);
            return null;
        } catch (Exception e) {
            System.err.println("❌ Error fetching users by role from rental-app: " + e.getMessage());
            return null;
        }
    }

    /**
     * Get Accommodation Owners from rental-app
     */
    public List<EndUserDTO> getAccommodationOwners() {
        return getUsersByRole("Accomodation Owner");
    }

    /**
     * Get specific Accommodation Owner by username
     */
    public EndUserDTO getAccommodationOwnerByUsername(String username) {
        try {
            List<EndUserDTO> owners = getAccommodationOwners();
            if (owners != null) {
                return owners.stream()
                        .filter(owner -> owner.getUsername().equalsIgnoreCase(username))
                        .findFirst()
                        .orElse(null);
            }
            return null;
        } catch (Exception e) {
            System.err.println("❌ Error finding owner by username: " + e.getMessage());
            return null;
        }
    }
}
