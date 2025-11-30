package apap.ti._5.accomodation_2306221352_be.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import apap.ti._5.accomodation_2306221352_be.security.jwt.AuthTokenFilter;
import jakarta.servlet.http.HttpServletResponse;

@Configuration
@EnableWebSecurity
public class WebSecurityConfig {

    @Autowired
    private AuthTokenFilter authTokenFilter;

    @Autowired
    private ApiKeyFilter apiKeyFilter;

    // ===================== JWT API SECURITY =====================
    @Bean
    @Order(1)
    public SecurityFilterChain jwtFilterChain(HttpSecurity http) throws Exception {
        http.securityMatcher("/api/**", "/swagger-ui/**", "/v3/api-docs/**", "/swagger-ui.html")
            .cors(Customizer.withDefaults())
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(requests -> requests
                // Swagger UI - public access
                .requestMatchers("/swagger-ui/**", "/v3/api-docs/**", "/swagger-ui.html").permitAll()
                
                // Public endpoints - tidak perlu login
                .requestMatchers("/api/accommodation-reviews/read/**").permitAll()
                
                // API Key protected endpoints - permitAll karena sudah dilindungi API Key Filter
                .requestMatchers("PUT", "/api/bookings/status/pay").permitAll()
                
                // Auth info endpoints - semua authenticated user
                .requestMatchers("/api/auth/me").authenticated()
                .requestMatchers("/api/auth/validate").authenticated()
                
                // Property endpoints - GET (read) accessible by all authenticated users
                .requestMatchers("GET", "/api/property", "/api/property/*").hasAnyAuthority("Superadmin", "Accomodation Owner", "Customer")
                
                // Property endpoints - POST/PUT/DELETE only for Superadmin and Accommodation Owner
                .requestMatchers("POST", "/api/property/create").hasAnyAuthority("Superadmin", "Accomodation Owner")
                .requestMatchers("GET", "/api/property/update/*").hasAnyAuthority("Superadmin", "Accomodation Owner")
                .requestMatchers("PUT", "/api/property/update").hasAnyAuthority("Superadmin", "Accomodation Owner")
                .requestMatchers("DELETE", "/api/property/delete/*").hasAnyAuthority("Superadmin", "Accomodation Owner")
                
                // Room Type endpoints - only Superadmin and Accommodation Owner
                .requestMatchers("GET", "/api/property/updateroom/*").hasAnyAuthority("Superadmin", "Accomodation Owner")
                .requestMatchers("POST", "/api/property/updateroom").hasAnyAuthority("Superadmin", "Accomodation Owner")
                
                // Room Maintenance endpoints - only Superadmin and Accommodation Owner
                .requestMatchers("POST", "/api/property/maintenance/add").hasAnyAuthority("Superadmin", "Accomodation Owner")
                
                // Booking endpoints
                .requestMatchers("GET", "/api/bookings", "/api/bookings/*").hasAnyAuthority("Superadmin", "Accomodation Owner", "Customer")
                .requestMatchers("GET", "/api/bookings/create/*").hasAuthority("Customer")
                .requestMatchers("POST", "/api/bookings/create").hasAuthority("Customer")
                .requestMatchers("PUT", "/api/bookings/update").hasAuthority("Customer")
                .requestMatchers("POST", "/api/bookings/status/cancel").hasAuthority("Customer")
                .requestMatchers("POST", "/api/bookings/status/refund").hasAnyAuthority("Superadmin", "Accomodation Owner")
                .requestMatchers("GET", "/api/bookings/chart").hasAnyAuthority("Superadmin", "Accomodation Owner")
                
                // Support Ticket endpoints - RBAC based on requirements
                // Get All Tickets - Superadmin, Customer, and all Vendors (filtering done in service layer)
                .requestMatchers("GET", "/api/support-tickets").hasAnyAuthority("Superadmin", "Customer", "Accomodation Owner", "Flight Airline", "Rental Vendor", "Insurance Provider", "Tour Package Vendor")
                
                // Get Detail Ticket - Superadmin, Customer, and all Vendors (authorization done in service layer)
                .requestMatchers("GET", "/api/support-tickets/*").hasAnyAuthority("Superadmin", "Customer", "Accomodation Owner", "Flight Airline", "Rental Vendor", "Insurance Provider", "Tour Package Vendor")
                
                // Create Ticket - Only Customer
                .requestMatchers("POST", "/api/support-tickets").hasAuthority("Customer")
                
                // Update Ticket Status - Superadmin and all Vendors
                .requestMatchers("PATCH", "/api/support-tickets/*/status").hasAnyAuthority("Superadmin", "Accomodation Owner", "Flight Airline", "Rental Vendor", "Insurance Provider", "Tour Package Vendor")
                
                // Delete Ticket - Customer and Superadmin (with status validation in service)
                .requestMatchers("DELETE", "/api/support-tickets/*").hasAnyAuthority("Superadmin", "Customer")
                
                // Add Progress - Superadmin and all Vendors
                .requestMatchers("POST", "/api/support-tickets/*/progress").hasAnyAuthority("Superadmin", "Accomodation Owner", "Flight Airline", "Rental Vendor", "Insurance Provider", "Tour Package Vendor")
                
                // Delete Progress - Creator only (validation in service layer)
                .requestMatchers("DELETE", "/api/support-tickets/*/progress/*").hasAnyAuthority("Superadmin", "Accomodation Owner", "Flight Airline", "Rental Vendor", "Insurance Provider", "Tour Package Vendor")
                
                // Add Message - All authenticated users
                .requestMatchers("POST", "/api/support-tickets/*/messages").authenticated()
                
                // Get Messages - All authenticated users
                .requestMatchers("GET", "/api/support-tickets/*/messages").authenticated()
                
                // Accommodation reviews - authenticated users
                .requestMatchers("/api/accommodation-reviews/**").authenticated()
                
                .anyRequest().authenticated()
            )
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            // API Key Filter runs BEFORE JWT Auth Filter
            .addFilterBefore(apiKeyFilter, UsernamePasswordAuthenticationFilter.class)
            .addFilterBefore(authTokenFilter, UsernamePasswordAuthenticationFilter.class)
            .exceptionHandling(e -> e
                .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED))
                .accessDeniedHandler((request, response, accessDeniedException) -> {
                    response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                    response.getWriter().write("Anda Tidak Memiliki Akses ke Endpoint Ini!");
                })
            );

        return http.build();
    }
}
