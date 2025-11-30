package apap.ti._5.accomodation_2306221352_be.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class ApiKeyFilter extends OncePerRequestFilter {

    @Value("${accommodation-be.app.apiKey}")
    private String apiKey;

    // Path yang memerlukan API KEY (hanya untuk PUT method)
    private final List<String> protectedPaths = List.of(
            "/api/bookings/status/pay"  // Update payment status - dipanggil oleh Bill service
    );

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String path = request.getRequestURI();
        String method = request.getMethod();
        
        // Hanya check API KEY untuk PUT request ke protected paths
        boolean needApiKey = "PUT".equalsIgnoreCase(method) && 
                protectedPaths.stream().anyMatch(path::startsWith);

        if (needApiKey) {
            String requestApiKey = request.getHeader("API-KEY");

            if (requestApiKey == null || !requestApiKey.equals(apiKey)) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.getWriter().write("Invalid API Key");
                return;
            }
        }

        filterChain.doFilter(request, response);
    }
}