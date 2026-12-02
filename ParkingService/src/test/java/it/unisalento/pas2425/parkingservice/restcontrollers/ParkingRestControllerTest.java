package it.unisalento.pas2425.parkingservice.restcontrollers;

import com.fasterxml.jackson.databind.ObjectMapper;
import it.unisalento.pas2425.parkingservice.domain.Parking;
import it.unisalento.pas2425.parkingservice.domain.ParkingStatus;
import it.unisalento.pas2425.parkingservice.dto.ParkingDTO;
import it.unisalento.pas2425.parkingservice.dto.ParkingListDTO;
import it.unisalento.pas2425.parkingservice.dto.ParkingQueryDTO;
import it.unisalento.pas2425.parkingservice.repositories.ParkingRepository;
import it.unisalento.pas2425.parkingservice.security.JwtUtilities;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.*;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ParkingRestController.class)
@AutoConfigureMockMvc(addFilters = false)
@DisplayName("ParkingRestController Integration Tests")
public class ParkingRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ParkingRepository parkingRepository;

    @MockitoBean
    private JwtUtilities jwtUtilities;

    @MockitoBean
    private RabbitTemplate rabbitTemplate;

    private final String VALID_JWT = "Bearer valid-token";
    private final String USER_ID = "providerUser123";

    private void mockJwtExtractionSuccess() {
        when(jwtUtilities.extractClaim(anyString(), any())).thenReturn(USER_ID);
    }

    @Test
    @DisplayName("GET /api/parking/ - get all parkings")
    void getAllParkings_ReturnsList() throws Exception {
        Parking parking = new Parking();
        parking.setId("1");
        parking.setProviderUserId(USER_ID);
        parking.setLatitude(10.0);
        parking.setLongitude(20.0);
        parking.setStatus(ParkingStatus.AVAILABLE);
        parking.setStartTime(new Date());
        parking.setReservationAttemptList(new ArrayList<>());

        when(parkingRepository.findAll()).thenReturn(Collections.singletonList(parking));

        mockMvc.perform(get("/api/parking/")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.parkingsList[0].id").value("1"));

        verify(parkingRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("GET /api/parking/getOwnParkings - valid token")
    void getOwnParkings_ReturnsUserParkings() throws Exception {
        mockJwtExtractionSuccess();

        Parking parking = new Parking();
        parking.setId("123");
        parking.setProviderUserId(USER_ID);
        parking.setLatitude(10.0);
        parking.setLongitude(20.0);
        parking.setStartTime(new Date());
        parking.setReservationAttemptList(new ArrayList<>());

        when(parkingRepository.findByProviderUserId(USER_ID)).thenReturn(Collections.singletonList(parking));

        mockMvc.perform(get("/api/parking/getOwnParkings")
                        .header("Authorization", VALID_JWT))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.parkingsList[0].id").value("123"));
    }

    @Test
    @DisplayName("GET /api/parking/{id} - existing ID")
    void getById_ReturnsParking() throws Exception {
        Parking parking = new Parking();
        parking.setId("321");
        parking.setProviderUserId(USER_ID);
        parking.setLatitude(1.0);
        parking.setLongitude(2.0);
        parking.setStartTime(new Date());
        parking.setReservationAttemptList(new ArrayList<>());

        when(parkingRepository.findById("321")).thenReturn(Optional.of(parking));

        mockMvc.perform(get("/api/parking/321"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("321"));
    }

    @Test
    @DisplayName("GET /api/parking/{id} - non-existing ID")
    void getById_NotFound() throws Exception {
        when(parkingRepository.findById("999")).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/parking/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("POST /api/parking/batch - fetch multiple parkings")
    void getByIds_ReturnsMatchingParkings() throws Exception {
        Parking parking = new Parking();
        parking.setId("1");
        parking.setProviderUserId(USER_ID);
        parking.setLatitude(1.0);
        parking.setLongitude(1.0);
        parking.setStartTime(new Date());
        parking.setReservationAttemptList(new ArrayList<>());

        ParkingQueryDTO queryDTO = new ParkingQueryDTO();
        queryDTO.setRequestedParkingsIds(Collections.singletonList("1"));

        when(parkingRepository.findAllById(Collections.singletonList("1")))
                .thenReturn(Collections.singletonList(parking));

        mockMvc.perform(post("/api/parking/batch")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(queryDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.parkingsList[0].id").value("1"));
    }

    @Test
    @DisplayName("GET /api/parking/getVehicleTypes - returns enum list")
    void getVehicleTypes_ReturnsEnumList() throws Exception {
        mockMvc.perform(get("/api/parking/getVehicleTypes")
                        .header("Authorization", VALID_JWT))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0]").exists());
    }
}
