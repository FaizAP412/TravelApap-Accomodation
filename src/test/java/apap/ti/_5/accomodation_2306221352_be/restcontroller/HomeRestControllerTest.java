package apap.ti._5.accomodation_2306221352_be.restcontroller;

import apap.ti._5.accomodation_2306221352_be.restservice.AccommodationBookingRestService;
import apap.ti._5.accomodation_2306221352_be.restservice.PropertyRestService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
@DisplayName("Home REST Controller Tests")
class HomeRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PropertyRestService propertyRestService;

    @MockBean
    private AccommodationBookingRestService bookingRestService;

    @Test
    @DisplayName("Should retrieve dashboard stats successfully")
    void testGetDashboardStats_Success() throws Exception {
        when(propertyRestService.countAllProperties()).thenReturn(10L);
        when(bookingRestService.countAllBookings()).thenReturn(25L);

        mockMvc.perform(get("/api/dashboard-stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.totalProperties").value(10))
                .andExpect(jsonPath("$.totalBookings").value(25));

        verify(propertyRestService, times(1)).countAllProperties();
        verify(bookingRestService, times(1)).countAllBookings();
    }

    @Test
    @DisplayName("Should handle exception when property service fails")
    void testGetDashboardStats_PropertyServiceFails() throws Exception {
        when(propertyRestService.countAllProperties())
                .thenThrow(new RuntimeException("Database error"));

        mockMvc.perform(get("/api/dashboard-stats"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Gagal mengambil data statistik"));

        verify(propertyRestService, times(1)).countAllProperties();
        verify(bookingRestService, never()).countAllBookings();
    }

    @Test
    @DisplayName("Should handle exception when booking service fails")
    void testGetDashboardStats_BookingServiceFails() throws Exception {
        when(propertyRestService.countAllProperties()).thenReturn(10L);
        when(bookingRestService.countAllBookings())
                .thenThrow(new RuntimeException("Database error"));

        mockMvc.perform(get("/api/dashboard-stats"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Gagal mengambil data statistik"));

        verify(propertyRestService, times(1)).countAllProperties();
        verify(bookingRestService, times(1)).countAllBookings();
    }

    @Test
    @DisplayName("Should return zero when no properties and bookings")
    void testGetDashboardStats_EmptyData() throws Exception {
        when(propertyRestService.countAllProperties()).thenReturn(0L);
        when(bookingRestService.countAllBookings()).thenReturn(0L);

        mockMvc.perform(get("/api/dashboard-stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.totalProperties").value(0))
                .andExpect(jsonPath("$.totalBookings").value(0));

        verify(propertyRestService, times(1)).countAllProperties();
        verify(bookingRestService, times(1)).countAllBookings();
    }
}
