package it.unisalento.pas2425.bookingservice.restcontrollers;

import com.fasterxml.jackson.databind.ObjectMapper;
import it.unisalento.pas2425.bookingservice.domain.Reservation;
import it.unisalento.pas2425.bookingservice.repositories.ReservationRepository;
import it.unisalento.pas2425.bookingservice.security.JwtAuthenticationFilter;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
        controllers = AdminReportRestController.class,
        excludeFilters = @ComponentScan.Filter(
                type = FilterType.ASSIGNABLE_TYPE,
                classes = JwtAuthenticationFilter.class
        )
)
@AutoConfigureMockMvc(addFilters = false)
@DisplayName("AdminReportRestController Integration Tests (WebMvcTest)")
class AdminReportRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ReservationRepository reservationRepository;


    @Test
    @DisplayName("getHourlyReport should return hourly booking data when reservations exist")
    void getHourlyReport_Success_WithData() throws Exception {
        // Arrange
        List<Reservation> mockReservations = new ArrayList<>();

        // Prenotazioni per le 10:00
        mockReservations.add(createMockReservation(LocalDateTime.of(2025, 7, 5, 10, 0), 20.0));
        mockReservations.add(createMockReservation(LocalDateTime.of(2025, 7, 5, 10, 30), 15.0));

        // Prenotazioni per le 14:00
        mockReservations.add(createMockReservation(LocalDateTime.of(2025, 7, 5, 14, 0), 30.0));

        // Prenotazioni per le 20:00
        mockReservations.add(createMockReservation(LocalDateTime.of(2025, 7, 5, 20, 0), 25.0));
        mockReservations.add(createMockReservation(LocalDateTime.of(2025, 7, 5, 20, 15), 10.0));
        mockReservations.add(createMockReservation(LocalDateTime.of(2025, 7, 5, 20, 45), 5.0));

        // Prenotazione con tokenUsed nullo
        Reservation resNullToken = createMockReservation(LocalDateTime.of(2025, 7, 5, 11, 0), null);
        mockReservations.add(resNullToken);

        when(reservationRepository.findAll()).thenReturn(mockReservations);

        // Act & Assert
        mockMvc.perform(get("/api/reports/hourlyBookings")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(24)) // Dovrebbe sempre restituire 24 ore
                // Verifica l'ora 10
                .andExpect(jsonPath("$[10].hour").value(10))
                .andExpect(jsonPath("$[10].count").value(2))
                .andExpect(jsonPath("$[10].totalTokenUsed").value(35.0)) // Corrected JSON Path
                // Verifica l'ora 11 (con tokenUsed nullo)
                .andExpect(jsonPath("$[11].hour").value(11))
                .andExpect(jsonPath("$[11].count").value(1))
                .andExpect(jsonPath("$[11].totalTokenUsed").value(0.0)) // Corrected JSON Path
                // Verifica l'ora 14
                .andExpect(jsonPath("$[14].hour").value(14))
                .andExpect(jsonPath("$[14].count").value(1))
                .andExpect(jsonPath("$[14].totalTokenUsed").value(30.0)) // Corrected JSON Path
                // Verifica l'ora 20
                .andExpect(jsonPath("$[20].hour").value(20))
                .andExpect(jsonPath("$[20].count").value(3))
                .andExpect(jsonPath("$[20].totalTokenUsed").value(40.0)); // Corrected JSON Path

        verify(reservationRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("getHourlyReport should return all hours with zero count and total when no reservations exist")
    void getHourlyReport_Success_EmptyList() throws Exception {
        // Arrange
        when(reservationRepository.findAll()).thenReturn(new ArrayList<>()); // Nessuna prenotazione

        // Act & Assert
        mockMvc.perform(get("/api/reports/hourlyBookings")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(24)) // Dovrebbe comunque restituire 24 ore
                .andExpect(jsonPath("$[0].hour").value(0))
                .andExpect(jsonPath("$[0].count").value(0))
                .andExpect(jsonPath("$[0].totalTokenUsed").value(0.0)) // Corrected JSON Path
                .andExpect(jsonPath("$[23].hour").value(23))
                .andExpect(jsonPath("$[23].count").value(0))
                .andExpect(jsonPath("$[23].totalTokenUsed").value(0.0)); // Corrected JSON Path

        verify(reservationRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("getHourlyReport should handle reservations with null createdAt gracefully")
    void getHourlyReport_NullCreatedAt() throws Exception {
        // Arrange
        List<Reservation> mockReservations = new ArrayList<>();
        Reservation resValid = createMockReservation(LocalDateTime.of(2025, 7, 5, 12, 0), 10.0);
        Reservation resNullCreatedAt = createMockReservation(null, 20.0); // createdAt nullo

        mockReservations.add(resValid);
        mockReservations.add(resNullCreatedAt);

        when(reservationRepository.findAll()).thenReturn(mockReservations);

        // Act & Assert
        mockMvc.perform(get("/api/reports/hourlyBookings")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(24))
                .andExpect(jsonPath("$[12].hour").value(12))
                .andExpect(jsonPath("$[12].count").value(1)) // Solo la prenotazione valida conta
                .andExpect(jsonPath("$[12].totalTokenUsed").value(10.0)); // Corrected JSON Path

        verify(reservationRepository, times(1)).findAll();
    }



    @Test
    @DisplayName("getGridReport should return empty list when no reservations exist")
    void getGridReport_Success_EmptyList() throws Exception {
        // Arrange
        when(reservationRepository.findAll()).thenReturn(new ArrayList<>());

        // Act & Assert
        mockMvc.perform(get("/api/reports/gridReport")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));

        verify(reservationRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("getGridReport should return empty list when no reservations have valid coordinates")
    void getGridReport_NoValidCoordinates() throws Exception {
        // Arrange
        List<Reservation> mockReservations = new ArrayList<>();
        mockReservations.add(createMockReservationWithCoords(null, 10.0, 5.0));
        mockReservations.add(createMockReservationWithCoords(41.0, null, 7.0));
        mockReservations.add(createMockReservationWithCoords(null, null, 12.0));

        when(reservationRepository.findAll()).thenReturn(mockReservations);

        // Act & Assert
        mockMvc.perform(get("/api/reports/gridReport")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));

        verify(reservationRepository, times(1)).findAll();
    }


    private Reservation createMockReservation(LocalDateTime createdAt, Double tokenUsed) {
        Reservation reservation = new Reservation();
        reservation.setId(java.util.UUID.randomUUID().toString());
        reservation.setCreatedAt(createdAt != null ? Date.from(createdAt.atZone(ZoneId.systemDefault()).toInstant()) : null);
        reservation.setTokenUsed(tokenUsed);
        return reservation;
    }

    private Reservation createMockReservationWithCoords(Double latitude, Double longitude, Double tokenUsed) {
        Reservation reservation = new Reservation();
        reservation.setId(java.util.UUID.randomUUID().toString());
        reservation.setLatitude(latitude);
        reservation.setLongitude(longitude);
        reservation.setTokenUsed(tokenUsed);
        reservation.setCreatedAt(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
        return reservation;
    }
}