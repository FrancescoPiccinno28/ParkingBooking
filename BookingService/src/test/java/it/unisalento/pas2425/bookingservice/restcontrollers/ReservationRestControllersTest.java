package it.unisalento.pas2425.bookingservice.restcontrollers;

import com.fasterxml.jackson.databind.ObjectMapper;
import it.unisalento.pas2425.bookingservice.domain.Reservation;
import it.unisalento.pas2425.bookingservice.dto.ReservationDTO;
import it.unisalento.pas2425.bookingservice.dto.ReservationListDTO;
import it.unisalento.pas2425.bookingservice.repositories.ReservationRepository;
import it.unisalento.pas2425.bookingservice.security.JwtUtilities;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.function.Function;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ReservationRestController.class)
@AutoConfigureMockMvc(addFilters = false)
@DisplayName("ReservationRestController Integration Tests (WebMvcTest)")
class ReservationRestControllersTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ReservationRepository reservationRepository;

    @MockitoBean
    private JwtUtilities jwtUtilities;

    private final String VALID_JWT = "Bearer mock-jwt-token";
    private final String USER_ID = "testUser123";
    private final String ANOTHER_USER_ID = "anotherUser456";


    // Metodo helper per simulare l'estrazione JWT con successo
    private void mockJwtExtractionSuccess(String userId) {
        doAnswer(invocation -> {
            String jwt = invocation.getArgument(0);
            Function<Claims, String> claimsResolver = invocation.getArgument(1);
            return userId; // Restituisce l'ID utente specificato
        }).when(jwtUtilities).extractClaim(anyString(), any(Function.class));
    }

    // Metodo helper per simulare l'estrazione JWT fallita
    private void mockJwtExtractionFailure() {
        doThrow(new RuntimeException("Invalid JWT")).when(jwtUtilities).extractClaim(anyString(), any(Function.class));
    }



    @Test
    @DisplayName("findOwnReservations should return own reservations when successful")
    void findOwnReservations_Success_WithData() throws Exception {
        // Arrange
        mockJwtExtractionSuccess(USER_ID); // Simula l'estrazione di USER_ID dal token

        Date now = new Date();
        Date startTime = new Date();

        Reservation res1 = new Reservation();
        res1.setId("res1");
        res1.setBuyerId(USER_ID);
        res1.setParkingId("park1");
        res1.setSagaId("saga1");
        res1.setTokenUsed(50.0);
        res1.setCreatedAt(now);
        res1.setStartTime(startTime);
        res1.setLatitude(40.0);
        res1.setLongitude(10.0);

        Reservation res2 = new Reservation();
        res2.setId("res2");
        res2.setBuyerId(USER_ID);
        res2.setParkingId("park2");
        res2.setSagaId("saga2");
        res2.setTokenUsed(75.0);
        res2.setCreatedAt(now);
        res2.setStartTime(Date.from(startTime.toInstant().plusSeconds(3600)));
        res2.setLatitude(40.1);
        res2.setLongitude(10.1);

        List<Reservation> mockReservations = Arrays.asList(res1, res2);
        when(reservationRepository.findByBuyerId(USER_ID)).thenReturn(mockReservations);

        // Act & Assert
        mockMvc.perform(get("/api/reservation/getOwn")
                        .header("Authorization", VALID_JWT)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reservations").isArray())
                .andExpect(jsonPath("$.reservations.length()").value(2))
                // Verifica la prima prenotazione
                .andExpect(jsonPath("$.reservations[0].id").value("res1"))
                .andExpect(jsonPath("$.reservations[0].userId").value(USER_ID))
                .andExpect(jsonPath("$.reservations[0].parkingId").value("park1"))
                .andExpect(jsonPath("$.reservations[0].sagaId").value("saga1"))
                .andExpect(jsonPath("$.reservations[0].tokenUsed").value(50.0))
                .andExpect(jsonPath("$.reservations[0].latitude").value(40.0))
                .andExpect(jsonPath("$.reservations[0].longitude").value(10.0))
                // Verifica la seconda prenotazione
                .andExpect(jsonPath("$.reservations[1].id").value("res2"))
                .andExpect(jsonPath("$.reservations[1].userId").value(USER_ID))
                .andExpect(jsonPath("$.reservations[1].parkingId").value("park2"))
                .andExpect(jsonPath("$.reservations[1].sagaId").value("saga2"))
                .andExpect(jsonPath("$.reservations[1].tokenUsed").value(75.0))
                .andExpect(jsonPath("$.reservations[1].latitude").value(40.1))
                .andExpect(jsonPath("$.reservations[1].longitude").value(10.1));


        verify(jwtUtilities, times(1)).extractClaim(eq(VALID_JWT.substring(7)), any(Function.class));
        verify(reservationRepository, times(1)).findByBuyerId(USER_ID);
    }

    @Test
    @DisplayName("findOwnReservations should return empty list when no reservations exist for the user")
    void findOwnReservations_Success_EmptyList() throws Exception {
        // Arrange
        mockJwtExtractionSuccess(USER_ID);

        when(reservationRepository.findByBuyerId(USER_ID)).thenReturn(new ArrayList<>());

        // Act & Assert
        mockMvc.perform(get("/api/reservation/getOwn")
                        .header("Authorization", VALID_JWT)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reservations").isArray())
                .andExpect(jsonPath("$.reservations").isEmpty());

        verify(jwtUtilities, times(1)).extractClaim(eq(VALID_JWT.substring(7)), any(Function.class));
        verify(reservationRepository, times(1)).findByBuyerId(USER_ID);
    }

    @Test
    @DisplayName("findOwnReservations should return Unauthorized for invalid JWT")
    void findOwnReservations_InvalidJwt() throws Exception {
        // Arrange
        mockJwtExtractionFailure(); // Simula fallimento estrazione JWT

        // Act & Assert
        mockMvc.perform(get("/api/reservation/getOwn")
                        .header("Authorization", "Bearer invalid-jwt-token")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnauthorized())
                .andExpect(result -> {
                    String responseBody = result.getResponse().getContentAsString();
                    assert responseBody.contains("Token jwt non valido");
                });

        verify(jwtUtilities, times(1)).extractClaim(anyString(), any(Function.class));
        verify(reservationRepository, never()).findByBuyerId(anyString());
    }



    @Test
    @DisplayName("findOwnReservationsByParkId should return own reservations when successful")
    void findOwnReservationsByParkId_Success_WithData() throws Exception {
        // Arrange
        mockJwtExtractionSuccess(USER_ID);

        Long parkingId = 123L;
        Date now = new Date();
        Date startTime = new Date();

        Reservation res1 = new Reservation();
        res1.setId("resA");
        res1.setBuyerId(USER_ID);
        res1.setParkingId("park1"); // Nota: il tuo repository findAllDistinctParkingIdByBuyerId non filtra per id di parking
        res1.setSagaId("sagaA");
        res1.setTokenUsed(20.0);
        res1.setCreatedAt(now);
        res1.setStartTime(startTime);

        Reservation res2 = new Reservation();
        res2.setId("resB");
        res2.setBuyerId(USER_ID);
        res2.setParkingId("park2");
        res2.setSagaId("sagaB");
        res2.setTokenUsed(30.0);
        res2.setCreatedAt(now);
        res2.setStartTime(Date.from(startTime.toInstant().plusSeconds(3600)));;

        List<Reservation> mockReservations = Arrays.asList(res1, res2);
        // Nota: Il tuo metodo findDistinctParkingIdByBuyerId nel repository non prende il `parkingId` come parametro.
        // Questo test simulerà solo il recupero delle prenotazioni distinte per l'utente.
        when(reservationRepository.findDistinctParkingIdByBuyerId(USER_ID)).thenReturn(mockReservations);

        // Act & Assert
        mockMvc.perform(get("/api/reservation/getOwnByParking/{id}", parkingId)
                        .header("Authorization", VALID_JWT)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reservations").isArray())
                .andExpect(jsonPath("$.reservations.length()").value(2))
                // Verifica la prima prenotazione
                .andExpect(jsonPath("$.reservations[0].id").value("resA"))
                .andExpect(jsonPath("$.reservations[0].userId").value(USER_ID))
                .andExpect(jsonPath("$.reservations[0].parkingId").value("park1"))
                .andExpect(jsonPath("$.reservations[0].sagaId").value("sagaA"))
                .andExpect(jsonPath("$.reservations[0].tokenUsed").value(20.0))
                // Verifica la seconda prenotazione
                .andExpect(jsonPath("$.reservations[1].id").value("resB"))
                .andExpect(jsonPath("$.reservations[1].userId").value(USER_ID))
                .andExpect(jsonPath("$.reservations[1].parkingId").value("park2"))
                .andExpect(jsonPath("$.reservations[1].sagaId").value("sagaB"))
                .andExpect(jsonPath("$.reservations[1].tokenUsed").value(30.0));

        verify(jwtUtilities, times(1)).extractClaim(eq(VALID_JWT.substring(7)), any(Function.class));
        verify(reservationRepository, times(1)).findDistinctParkingIdByBuyerId(USER_ID);
    }

    @Test
    @DisplayName("findOwnReservationsByParkId should return empty list when no reservations for the user and parking exist")
    void findOwnReservationsByParkId_Success_EmptyList() throws Exception {
        // Arrange
        mockJwtExtractionSuccess(USER_ID);
        Long parkingId = 999L; // Un ID parking che non dovrebbe trovare nulla

        when(reservationRepository.findDistinctParkingIdByBuyerId(USER_ID)).thenReturn(new ArrayList<>());

        // Act & Assert
        mockMvc.perform(get("/api/reservation/getOwnByParking/{id}", parkingId)
                        .header("Authorization", VALID_JWT)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reservations").isArray())
                .andExpect(jsonPath("$.reservations").isEmpty());

        verify(jwtUtilities, times(1)).extractClaim(eq(VALID_JWT.substring(7)), any(Function.class));
        verify(reservationRepository, times(1)).findDistinctParkingIdByBuyerId(USER_ID);
    }

    @Test
    @DisplayName("findOwnReservationsByParkId should return Unauthorized for invalid JWT")
    void findOwnReservationsByParkId_InvalidJwt() throws Exception {
        // Arrange
        mockJwtExtractionFailure();
        Long parkingId = 1L;

        // Act & Assert
        mockMvc.perform(get("/api/reservation/getOwnByParking/{id}", parkingId)
                        .header("Authorization", "Bearer invalid-jwt-token")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnauthorized())
                .andExpect(result -> {
                    String responseBody = result.getResponse().getContentAsString();
                    assert responseBody.contains("Token jwt non valido");
                });

        verify(jwtUtilities, times(1)).extractClaim(anyString(), any(Function.class));
        verify(reservationRepository, never()).findDistinctParkingIdByBuyerId(anyString());
    }

}