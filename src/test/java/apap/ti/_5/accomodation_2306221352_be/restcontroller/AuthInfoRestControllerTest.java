package apap.ti._5.accomodation_2306221352_be.restcontroller;

import apap.ti._5.accomodation_2306221352_be.security.jwt.JwtAuthenticationHelper;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
@DisplayName("Auth Info REST Controller Tests")
class AuthInfoRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private JwtAuthenticationHelper jwtHelper;

    // ==================== GET CURRENT USER TESTS ====================

    @Test
    @DisplayName("Should get current user successfully")
    void testGetCurrentUser_Success() throws Exception {
        String validToken = "valid.jwt.token";
        
        when(jwtHelper.extractTokenFromRequest(any(HttpServletRequest.class)))
                .thenReturn(validToken);
        when(jwtHelper.isTokenValid(validToken)).thenReturn(true);
        when(jwtHelper.getUserId(validToken)).thenReturn("123e4567-e89b-12d3-a456-426614174000");
        when(jwtHelper.getUsername(validToken)).thenReturn("johndoe");
        when(jwtHelper.getEmail(validToken)).thenReturn("john@example.com");
        when(jwtHelper.getName(validToken)).thenReturn("John Doe");
        when(jwtHelper.getRole(validToken)).thenReturn("CUSTOMER");

        mockMvc.perform(get("/api/auth/me")
                        .header("Authorization", "Bearer " + validToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Successfully retrieved user information"))
                .andExpect(jsonPath("$.data.id").value("123e4567-e89b-12d3-a456-426614174000"))
                .andExpect(jsonPath("$.data.username").value("johndoe"))
                .andExpect(jsonPath("$.data.email").value("john@example.com"))
                .andExpect(jsonPath("$.data.name").value("John Doe"))
                .andExpect(jsonPath("$.data.role").value("CUSTOMER"));

        verify(jwtHelper, times(1)).extractTokenFromRequest(any(HttpServletRequest.class));
        verify(jwtHelper, times(1)).isTokenValid(validToken);
    }

    @Test
    @DisplayName("Should return unauthorized when no token provided")
    void testGetCurrentUser_NoToken() throws Exception {
        when(jwtHelper.extractTokenFromRequest(any(HttpServletRequest.class)))
                .thenReturn(null);

        mockMvc.perform(get("/api/auth/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.message").value("No token provided"));

        verify(jwtHelper, times(1)).extractTokenFromRequest(any(HttpServletRequest.class));
        verify(jwtHelper, never()).isTokenValid(anyString());
    }

    @Test
    @DisplayName("Should return unauthorized when token is invalid")
    void testGetCurrentUser_InvalidToken() throws Exception {
        String invalidToken = "invalid.jwt.token";
        
        when(jwtHelper.extractTokenFromRequest(any(HttpServletRequest.class)))
                .thenReturn(invalidToken);
        when(jwtHelper.isTokenValid(invalidToken)).thenReturn(false);

        mockMvc.perform(get("/api/auth/me")
                        .header("Authorization", "Bearer " + invalidToken))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.message").value("Invalid or expired token"));

        verify(jwtHelper, times(1)).extractTokenFromRequest(any(HttpServletRequest.class));
        verify(jwtHelper, times(1)).isTokenValid(invalidToken);
    }

    @Test
    @DisplayName("Should handle exception when extracting user info")
    void testGetCurrentUser_Exception() throws Exception {
        String validToken = "valid.jwt.token";
        
        when(jwtHelper.extractTokenFromRequest(any(HttpServletRequest.class)))
                .thenReturn(validToken);
        when(jwtHelper.isTokenValid(validToken)).thenReturn(true);
        when(jwtHelper.getUserId(validToken))
                .thenThrow(new RuntimeException("JWT parsing error"));

        mockMvc.perform(get("/api/auth/me")
                        .header("Authorization", "Bearer " + validToken))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.message").value("Error retrieving user information: JWT parsing error"));

        verify(jwtHelper, times(1)).extractTokenFromRequest(any(HttpServletRequest.class));
        verify(jwtHelper, times(1)).isTokenValid(validToken);
    }

    // ==================== VALIDATE TOKEN TESTS ====================

    @Test
    @DisplayName("Should validate token successfully")
    void testValidateToken_Success() throws Exception {
        String validToken = "valid.jwt.token";
        
        when(jwtHelper.extractTokenFromRequest(any(HttpServletRequest.class)))
                .thenReturn(validToken);
        when(jwtHelper.isTokenValid(validToken)).thenReturn(true);

        mockMvc.perform(get("/api/auth/validate")
                        .header("Authorization", "Bearer " + validToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Token is valid"))
                .andExpect(jsonPath("$.data").value(true));

        verify(jwtHelper, times(1)).extractTokenFromRequest(any(HttpServletRequest.class));
        verify(jwtHelper, times(1)).isTokenValid(validToken);
    }

    @Test
    @DisplayName("Should return invalid when token is expired")
    void testValidateToken_Invalid() throws Exception {
        String expiredToken = "expired.jwt.token";
        
        when(jwtHelper.extractTokenFromRequest(any(HttpServletRequest.class)))
                .thenReturn(expiredToken);
        when(jwtHelper.isTokenValid(expiredToken)).thenReturn(false);

        mockMvc.perform(get("/api/auth/validate")
                        .header("Authorization", "Bearer " + expiredToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Token is invalid"))
                .andExpect(jsonPath("$.data").value(false));

        verify(jwtHelper, times(1)).extractTokenFromRequest(any(HttpServletRequest.class));
        verify(jwtHelper, times(1)).isTokenValid(expiredToken);
    }

    @Test
    @DisplayName("Should return unauthorized when no token for validation")
    void testValidateToken_NoToken() throws Exception {
        when(jwtHelper.extractTokenFromRequest(any(HttpServletRequest.class)))
                .thenReturn(null);

        mockMvc.perform(get("/api/auth/validate"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.message").value("No token provided"))
                .andExpect(jsonPath("$.data").value(false));

        verify(jwtHelper, times(1)).extractTokenFromRequest(any(HttpServletRequest.class));
        verify(jwtHelper, never()).isTokenValid(anyString());
    }

    @Test
    @DisplayName("Should handle exception during token validation")
    void testValidateToken_Exception() throws Exception {
        String validToken = "valid.jwt.token";
        
        when(jwtHelper.extractTokenFromRequest(any(HttpServletRequest.class)))
                .thenReturn(validToken);
        when(jwtHelper.isTokenValid(validToken))
                .thenThrow(new RuntimeException("JWT validation error"));

        mockMvc.perform(get("/api/auth/validate")
                        .header("Authorization", "Bearer " + validToken))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.message").value("Error validating token: JWT validation error"))
                .andExpect(jsonPath("$.data").value(false));

        verify(jwtHelper, times(1)).extractTokenFromRequest(any(HttpServletRequest.class));
        verify(jwtHelper, times(1)).isTokenValid(validToken);
    }
}
