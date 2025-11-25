package apap.ti._5.accomodation_2306221352_be.restcontroller;

import apap.ti._5.accomodation_2306221352_be.restdto.response.BaseResponseDTO;
import apap.ti._5.accomodation_2306221352_be.security.jwt.JwtAuthenticationHelper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * Controller untuk mengecek informasi user yang sedang login
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthInfoRestController {

    private final JwtAuthenticationHelper jwtHelper;

    /**
     * Endpoint untuk mendapatkan informasi user yang sedang login
     * GET /api/auth/me
     */
    @GetMapping("/me")
    public ResponseEntity<BaseResponseDTO<Map<String, String>>> getCurrentUser(HttpServletRequest request) {
        var baseResponseDTO = new BaseResponseDTO<Map<String, String>>();

        try {
            String token = jwtHelper.extractTokenFromRequest(request);
            
            if (token == null) {
                baseResponseDTO.setStatus(HttpStatus.UNAUTHORIZED.value());
                baseResponseDTO.setMessage("No token provided");
                baseResponseDTO.setTimestamp(new Date());
                return new ResponseEntity<>(baseResponseDTO, HttpStatus.UNAUTHORIZED);
            }

            if (!jwtHelper.isTokenValid(token)) {
                baseResponseDTO.setStatus(HttpStatus.UNAUTHORIZED.value());
                baseResponseDTO.setMessage("Invalid or expired token");
                baseResponseDTO.setTimestamp(new Date());
                return new ResponseEntity<>(baseResponseDTO, HttpStatus.UNAUTHORIZED);
            }

            Map<String, String> userInfo = new HashMap<>();
            userInfo.put("id", jwtHelper.getUserId(token));
            userInfo.put("username", jwtHelper.getUsername(token));
            userInfo.put("email", jwtHelper.getEmail(token));
            userInfo.put("name", jwtHelper.getName(token));
            userInfo.put("role", jwtHelper.getRole(token));

            baseResponseDTO.setStatus(HttpStatus.OK.value());
            baseResponseDTO.setMessage("Successfully retrieved user information");
            baseResponseDTO.setTimestamp(new Date());
            baseResponseDTO.setData(userInfo);

            return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);

        } catch (Exception e) {
            baseResponseDTO.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            baseResponseDTO.setMessage("Error retrieving user information: " + e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Endpoint untuk validasi token
     * GET /api/auth/validate
     */
    @GetMapping("/validate")
    public ResponseEntity<BaseResponseDTO<Boolean>> validateToken(HttpServletRequest request) {
        var baseResponseDTO = new BaseResponseDTO<Boolean>();

        try {
            String token = jwtHelper.extractTokenFromRequest(request);
            
            if (token == null) {
                baseResponseDTO.setStatus(HttpStatus.UNAUTHORIZED.value());
                baseResponseDTO.setMessage("No token provided");
                baseResponseDTO.setTimestamp(new Date());
                baseResponseDTO.setData(false);
                return new ResponseEntity<>(baseResponseDTO, HttpStatus.UNAUTHORIZED);
            }

            boolean isValid = jwtHelper.isTokenValid(token);

            baseResponseDTO.setStatus(HttpStatus.OK.value());
            baseResponseDTO.setMessage(isValid ? "Token is valid" : "Token is invalid");
            baseResponseDTO.setTimestamp(new Date());
            baseResponseDTO.setData(isValid);

            return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);

        } catch (Exception e) {
            baseResponseDTO.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            baseResponseDTO.setMessage("Error validating token: " + e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            baseResponseDTO.setData(false);
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
