package apap.ti._5.accomodation_2306221352_be.restcontroller;

import apap.ti._5.accomodation_2306221352_be.restservice.PropertyRestServiceImpl;
import apap.ti._5.accomodation_2306221352_be.restservice.AccommodationBookingRestService;
import apap.ti._5.accomodation_2306221352_be.restservice.AccommodationBookingRestServiceImpl;
import apap.ti._5.accomodation_2306221352_be.restservice.PropertyRestService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class HomeRestController {

    private final PropertyRestService propertyService;
    private final AccommodationBookingRestService bookingService;

    @GetMapping("/dashboard-stats")
    public ResponseEntity<Map<String, Object>> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();
        
        try {
            long totalProperties = propertyService.countAllProperties();
            long totalBookings = bookingService.countAllBookings();
            
            stats.put("success", true);
            stats.put("totalProperties", totalProperties);
            stats.put("totalBookings", totalBookings);
            
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            stats.put("success", false);
            stats.put("message", "Gagal mengambil data statistik");
            return ResponseEntity.status(500).body(stats);
        }
    }
}