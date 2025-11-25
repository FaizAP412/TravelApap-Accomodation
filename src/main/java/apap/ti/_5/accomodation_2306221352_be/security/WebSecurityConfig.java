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

    // ===================== JWT API SECURITY =====================
    @Bean
    @Order(1)
    public SecurityFilterChain jwtFilterChain(HttpSecurity http) throws Exception {
        http.securityMatcher("/api/**")
            .cors(Customizer.withDefaults())
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(requests -> requests
                // Public endpoints - tidak perlu login
                .requestMatchers("/api/accommodation-reviews/read/**").permitAll()
                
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
                
                // Support tickets - authenticated users
                .requestMatchers("/api/support-tickets/**").authenticated()
                
                // Accommodation reviews - authenticated users
                .requestMatchers("/api/accommodation-reviews/**").authenticated()
                
                .anyRequest().authenticated()
            )
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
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
