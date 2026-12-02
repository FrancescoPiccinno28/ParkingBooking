package it.unisalento.pas2425.bookingservice.restcontrollers;

import com.fasterxml.jackson.databind.ObjectMapper;
import it.unisalento.pas2425.bookingservice.contracts.commands.parking.ExchangeParkingCommand;
import it.unisalento.pas2425.bookingservice.contracts.commands.wallet.AllocateTokenCommand;
import it.unisalento.pas2425.bookingservice.domain.SagaState;
import it.unisalento.pas2425.bookingservice.domain.SagaStatus;
import it.unisalento.pas2425.bookingservice.dto.sagaDto.SagaListDTO;
import it.unisalento.pas2425.bookingservice.dto.sagaDto.SagaStartDTO;
import it.unisalento.pas2425.bookingservice.dto.sagaDto.SagaStateDTO;
import it.unisalento.pas2425.bookingservice.dto.sagaDto.ValidationDTO;
import it.unisalento.pas2425.bookingservice.repositories.SagaStateRepository;
import it.unisalento.pas2425.bookingservice.security.JwtUtilities;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(BookingRestControllers.class)
@AutoConfigureMockMvc(addFilters = false)
@DisplayName("BookingRestControllers Integration Tests (WebMvcTest)")
class BookingRestControllersTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private SagaStateRepository sagaStateRepository;

    @MockitoBean
    private RabbitTemplate rabbitTemplate;

    @MockitoBean
    private JwtUtilities jwtUtilities;

    private final String VALID_JWT = "Bearer mock-jwt-token";
    private final String USER_ID = "testUser123";


    private void mockJwtExtractionSuccess() {
        doAnswer(invocation -> {
            String jwt = invocation.getArgument(0);
            Function<Claims, String> claimsResolver = invocation.getArgument(1);

            return USER_ID;
        }).when(jwtUtilities).extractClaim(anyString(), any(Function.class));
    }


    @Test
    @DisplayName("startSaga should successfully initiate a saga and send a command")
    void startSaga_Success() throws Exception {
        SagaStartDTO sagaStartDTO = new SagaStartDTO();
        sagaStartDTO.setBuyerId("buyer123");
        sagaStartDTO.setParkingId("parking456");
        sagaStartDTO.setAmount(100.0);

        ArgumentCaptor<SagaState> sagaStateCaptor = ArgumentCaptor.forClass(SagaState.class);

        when(sagaStateRepository.save(sagaStateCaptor.capture())).thenAnswer(invocation -> {
            SagaState capturedSagaState = invocation.getArgument(0);
            if (capturedSagaState.getId() == null) {
                capturedSagaState.setId(UUID.randomUUID().toString());
            }
            return capturedSagaState;
        });

        // Act & Assert
        mockMvc.perform(post("/api/booking/startSaga")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sagaStartDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.buyerId").value("buyer123"))
                .andExpect(jsonPath("$.parkingId").value("parking456"))
                .andExpect(jsonPath("$.amount").value(100.0));

        verify(sagaStateRepository, times(1)).save(any(SagaState.class));

        SagaState capturedSagaState = sagaStateCaptor.getValue();

        assert capturedSagaState.getStatus() == SagaStatus.STARTED;
        assert capturedSagaState.getBuyerId().equals(sagaStartDTO.getBuyerId());
        assert capturedSagaState.getParkingId().equals(sagaStartDTO.getParkingId());
        assert capturedSagaState.getAmount()==(sagaStartDTO.getAmount());
        assert capturedSagaState.getCreatedAt() != null;
        assert capturedSagaState.getUpdatedAt() != null;
        assert capturedSagaState.getId() != null;

        ArgumentCaptor<AllocateTokenCommand> commandCaptor = ArgumentCaptor.forClass(AllocateTokenCommand.class);
        verify(rabbitTemplate, times(1)).convertAndSend(
                eq("saga-topic-exchange"),
                eq("commands-wallet.allocateToken"),
                commandCaptor.capture()
        );

        AllocateTokenCommand capturedCommand = commandCaptor.getValue();
        assert capturedCommand.getAmount()==(sagaStartDTO.getAmount());
        assert capturedCommand.getSagaId().equals(capturedSagaState.getId());
        assert capturedCommand.getBuyerId().equals(sagaStartDTO.getBuyerId());
    }

    //------------------------------------------------------------------------------------------------------------------

    @Test
    @DisplayName("getAllSaga should return empty list when no sagas exist")
    void getAllSaga_Success_EmptyList() throws Exception {
        // Arrange
        when(sagaStateRepository.findAll()).thenReturn(new ArrayList<>());

        // Act & Assert
        mockMvc.perform(get("/api/booking/get")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sagaStateList").isArray())
                .andExpect(jsonPath("$.sagaStateList").isEmpty());

        verify(sagaStateRepository, times(1)).findAll();
    }

    //------------------------------------------------------------------------------------------------------------------

    @Test
    @DisplayName("getAllSaga should return list of sagas when they exist")
    void getAllSaga_Success_WithData() throws Exception {
        // Arrange
        Date now = new Date();

        SagaState saga1 = new SagaState();
        saga1.setId("saga1");
        saga1.setBuyerId("buyerA");
        saga1.setSellerId("sellerX");
        saga1.setParkingId("parkingP");
        saga1.setStatus(SagaStatus.COMPLETED);
        saga1.setUpdatedAt(now);
        saga1.setMessage("Saga completed successfully");

        SagaState saga2 = new SagaState();
        saga2.setId("saga2");
        saga2.setBuyerId("buyerB");
        saga2.setSellerId("sellerY");
        saga2.setParkingId("parkingQ");
        saga2.setStatus(SagaStatus.FAILED);
        saga2.setUpdatedAt(now);
        saga2.setMessage("Payment failed");

        List<SagaState> mockSagas = Arrays.asList(saga1, saga2);
        when(sagaStateRepository.findAll()).thenReturn(mockSagas);

        // Act & Assert
        mockMvc.perform(get("/api/booking/get")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sagaStateList").isArray())
                .andExpect(jsonPath("$.sagaStateList.length()").value(2))
                .andExpect(jsonPath("$.sagaStateList[0].id").value("saga1"))
                .andExpect(jsonPath("$.sagaStateList[0].buyerId").value("buyerA"))
                .andExpect(jsonPath("$.sagaStateList[0].sellerId").value("sellerX"))
                .andExpect(jsonPath("$.sagaStateList[0].parkingId").value("parkingP"))
                .andExpect(jsonPath("$.sagaStateList[0].status").value("COMPLETED"))
                .andExpect(jsonPath("$.sagaStateList[0].message").value("Saga completed successfully"))
                .andExpect(jsonPath("$.sagaStateList[1].id").value("saga2"))
                .andExpect(jsonPath("$.sagaStateList[1].buyerId").value("buyerB"))
                .andExpect(jsonPath("$.sagaStateList[1].sellerId").value("sellerY"))
                .andExpect(jsonPath("$.sagaStateList[1].parkingId").value("parkingQ"))
                .andExpect(jsonPath("$.sagaStateList[1].status").value("FAILED"))
                .andExpect(jsonPath("$.sagaStateList[1].message").value("Payment failed"));

        verify(sagaStateRepository, times(1)).findAll();
    }

    //------------------------------------------------------------------------------------------------------------------

    @Test
    @DisplayName("buyerArrived should update saga status and return success")
    void buyerArrived_Success() throws Exception {
        // Arrange
        mockJwtExtractionSuccess(); // Mock JWT extraction to return a valid userId

        String sagaId = "saga123";
        ValidationDTO validationDTO = new ValidationDTO();
        validationDTO.setSagaId(sagaId);

        SagaState mockSaga = new SagaState();
        mockSaga.setId(sagaId);
        mockSaga.setStatus(SagaStatus.STARTED); 
        mockSaga.setBuyerId(USER_ID);
        when(sagaStateRepository.findById(sagaId)).thenReturn(Optional.of(mockSaga));

        ArgumentCaptor<SagaState> sagaStateCaptor = ArgumentCaptor.forClass(SagaState.class);
        when(sagaStateRepository.save(sagaStateCaptor.capture())).thenAnswer(invocation -> invocation.getArgument(0));

        // Act & Assert
        mockMvc.perform(post("/api/booking/buyerArrived")
                        .header("Authorization", VALID_JWT)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validationDTO)))
                .andExpect(status().isOk())
                .andExpect(result -> {
                    String responseBody = result.getResponse().getContentAsString();
                    assert responseBody.contains("Buyer {" + USER_ID + "}arrived successfully, waiting for seller confirmation");
                });

        verify(jwtUtilities, times(1)).extractClaim(eq(VALID_JWT.substring(7)), any(Function.class));
        verify(sagaStateRepository, times(1)).findById(sagaId);
        verify(sagaStateRepository, times(1)).save(any(SagaState.class));

        // Verify the captured SagaState
        SagaState savedSaga = sagaStateCaptor.getValue();
        assert savedSaga.getStatus() == SagaStatus.WAITING_FOR_SELLER_VALIDATION;
        assert savedSaga.getMessage().equals("Buyer arrived successfully, waiting for seller confirmation");
        assert savedSaga.getUpdatedAt() != null;
    }

    @Test
    @DisplayName("buyerArrived should return Unauthorized for invalid JWT")
    void buyerArrived_InvalidJwt() throws Exception {
        // Arrange
        doThrow(new RuntimeException("Invalid JWT")).when(jwtUtilities).extractClaim(anyString(), any(Function.class));

        ValidationDTO validationDTO = new ValidationDTO();
        validationDTO.setSagaId("anySagaId");

        // Act & Assert
        mockMvc.perform(post("/api/booking/buyerArrived")
                        .header("Authorization", "Bearer invalid-jwt")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validationDTO)))
                .andExpect(status().isUnauthorized())
                .andExpect(result -> {
                    String responseBody = result.getResponse().getContentAsString();
                    assert responseBody.contains("Token jwt non valido");
                });

        verify(jwtUtilities, times(1)).extractClaim(anyString(), any(Function.class));
        verify(sagaStateRepository, never()).findById(anyString()); // Should not proceed to repository
        verify(sagaStateRepository, never()).save(any(SagaState.class));
    }

    @Test
    @DisplayName("buyerArrived should return Not Found if saga does not exist")
    void buyerArrived_SagaNotFound() throws Exception {
        // Arrange
        mockJwtExtractionSuccess();

        String sagaId = "nonExistentSaga";
        ValidationDTO validationDTO = new ValidationDTO();
        validationDTO.setSagaId(sagaId);

        when(sagaStateRepository.findById(sagaId)).thenReturn(Optional.empty());

        // Act & Assert
        mockMvc.perform(post("/api/booking/buyerArrived")
                        .header("Authorization", VALID_JWT)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validationDTO)))
                .andExpect(status().isNotFound())
                .andExpect(result -> {
                    String responseBody = result.getResponse().getContentAsString();
                    assert responseBody.contains("Saga not found");
                });

        verify(jwtUtilities, times(1)).extractClaim(eq(VALID_JWT.substring(7)), any(Function.class));
        verify(sagaStateRepository, times(1)).findById(sagaId);
        verify(sagaStateRepository, never()).save(any(SagaState.class));
    }

    //------------------------------------------------------------------------------------------------------------------

    @Test
    @DisplayName("sellerValidation should update saga status and send parking exchange command")
    void sellerValidation_Success() throws Exception {

        mockJwtExtractionSuccess();

        String sagaId = "saga456";
        ValidationDTO validationDTO = new ValidationDTO();
        validationDTO.setSagaId(sagaId);

        SagaState mockSaga = new SagaState();
        mockSaga.setId(sagaId);
        mockSaga.setStatus(SagaStatus.WAITING_FOR_SELLER_VALIDATION); // Required initial status
        mockSaga.setBuyerId("buyerIdFromSaga");
        mockSaga.setParkingId("parkingIdFromSaga");

        when(sagaStateRepository.findById(sagaId)).thenReturn(Optional.of(mockSaga));

        //cattura il sagastate dlel controller
        ArgumentCaptor<SagaState> sagaStateCaptor = ArgumentCaptor.forClass(SagaState.class);
        when(sagaStateRepository.save(sagaStateCaptor.capture())).thenAnswer(invocation -> invocation.getArgument(0));

        ArgumentCaptor<ExchangeParkingCommand> commandCaptor = ArgumentCaptor.forClass(ExchangeParkingCommand.class);


        // Act & Assert
        mockMvc.perform(post("/api/booking/sellerValidation")
                        .header("Authorization", VALID_JWT)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validationDTO)))
                .andExpect(status().isOk())
                .andExpect(result -> {
                    String responseBody = result.getResponse().getContentAsString();
                    assert responseBody.contains("Seller validation completed successfully");
                });

        verify(jwtUtilities, times(1)).extractClaim(eq(VALID_JWT.substring(7)), any(Function.class));
        verify(sagaStateRepository, times(1)).findById(sagaId);
        verify(sagaStateRepository, times(1)).save(any(SagaState.class));
        verify(rabbitTemplate, times(1)).convertAndSend(
                eq("saga-topic-exchange"),
                eq("commands-parking.exchangeParking"),
                commandCaptor.capture()
        );

        // Verify the captured SagaState
        SagaState savedSaga = sagaStateCaptor.getValue();
        assert savedSaga.getStatus() == SagaStatus.PARKING_EXCHANGE_PENDING;
        assert savedSaga.getMessage().equals("Seller validation completed successfully");
        assert savedSaga.getUpdatedAt() != null;

        // Verify the sent command
        ExchangeParkingCommand sentCommand = commandCaptor.getValue();
        assert sentCommand.getSagaId().equals(sagaId);
        assert sentCommand.getBuyerId().equals("buyerIdFromSaga");
        assert sentCommand.getParkingId().equals("parkingIdFromSaga");
    }

    @Test
    @DisplayName("sellerValidation should return Unauthorized for invalid JWT")
    void sellerValidation_InvalidJwt() throws Exception {
        // Arrange
        doThrow(new RuntimeException("Invalid JWT")).when(jwtUtilities).extractClaim(anyString(), any(Function.class));

        ValidationDTO validationDTO = new ValidationDTO();
        validationDTO.setSagaId("anySagaId");

        // Act & Assert
        mockMvc.perform(post("/api/booking/sellerValidation")
                        .header("Authorization", "Bearer invalid-jwt")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validationDTO)))
                .andExpect(status().isUnauthorized())
                .andExpect(result -> {
                    String responseBody = result.getResponse().getContentAsString();
                    assert responseBody.contains("Token jwt non valido");
                });

        verify(jwtUtilities, times(1)).extractClaim(anyString(), any(Function.class));
        verify(sagaStateRepository, never()).findById(anyString());
        verify(sagaStateRepository, never()).save(any(SagaState.class));
        verify(rabbitTemplate, never()).convertAndSend(anyString(), anyString(), any(ExchangeParkingCommand.class));
    }

    @Test
    @DisplayName("sellerValidation should return Bad Request if saga status is not WAITING_FOR_SELLER_VALIDATION")
    void sellerValidation_InvalidSagaStatus() throws Exception {
        // Arrange
        mockJwtExtractionSuccess();

        String sagaId = "saga789";
        ValidationDTO validationDTO = new ValidationDTO();
        validationDTO.setSagaId(sagaId);

        SagaState mockSaga = new SagaState();
        mockSaga.setId(sagaId);
        mockSaga.setStatus(SagaStatus.STARTED); // Invalid status for seller validation

        when(sagaStateRepository.findById(sagaId)).thenReturn(Optional.of(mockSaga));

        // Act & Assert
        mockMvc.perform(post("/api/booking/sellerValidation")
                        .header("Authorization", VALID_JWT)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validationDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(result -> {
                    String responseBody = result.getResponse().getContentAsString();
                    assert responseBody.contains("Seller validation failed: another user has already been validated, transaction in progress");
                });

        verify(jwtUtilities, times(1)).extractClaim(eq(VALID_JWT.substring(7)), any(Function.class));
        verify(sagaStateRepository, times(1)).findById(sagaId);
        verify(sagaStateRepository, never()).save(any(SagaState.class)); // No save should happen
        verify(rabbitTemplate, never()).convertAndSend(anyString(), anyString(), any(ExchangeParkingCommand.class));
    }

    @Test
    @DisplayName("sellerValidation should return Not Found if saga does not exist")
    void sellerValidation_SagaNotFound() throws Exception {
        // Arrange
        mockJwtExtractionSuccess();

        String sagaId = "nonExistentSaga";
        ValidationDTO validationDTO = new ValidationDTO();
        validationDTO.setSagaId(sagaId);

        when(sagaStateRepository.findById(sagaId)).thenReturn(Optional.empty());


        mockMvc.perform(post("/api/booking/sellerValidation")
                        .header("Authorization", VALID_JWT)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validationDTO)))
                .andExpect(status().isNotFound()) // <-- Modifica questa riga da isInternalServerError() a isNotFound()
                .andExpect(result -> {
                    String responseBody = result.getResponse().getContentAsString();
                    assert responseBody.contains("Saga not found"); // Assicurati che questo messaggio corrisponda esattamente a quello del controller
                });

        verify(jwtUtilities, times(1)).extractClaim(eq(VALID_JWT.substring(7)), any(Function.class));
        verify(sagaStateRepository, times(1)).findById(sagaId);
        verify(sagaStateRepository, never()).save(any(SagaState.class));
        verify(rabbitTemplate, never()).convertAndSend(anyString(), anyString(), any(ExchangeParkingCommand.class));
    }


    //------------------------------------------------------------------------------------------------------------------

    @Test
    @DisplayName("getActiveSagas should return active sagas for the authenticated user")
    void getActiveSagas_Success() throws Exception {
        // Arrange
        mockJwtExtractionSuccess();

        Date now = new Date();
        SagaState activeSaga1 = new SagaState();
        activeSaga1.setId("sagaActive1");
        activeSaga1.setBuyerId(USER_ID);
        activeSaga1.setParkingId("parkingA");
        activeSaga1.setStatus(SagaStatus.STARTED);
        activeSaga1.setUpdatedAt(now);
        activeSaga1.setMessage("Saga started");

        SagaState activeSaga2 = new SagaState();
        activeSaga2.setId("sagaActive2");
        activeSaga2.setBuyerId(USER_ID);
        activeSaga2.setParkingId("parkingB");
        activeSaga2.setStatus(SagaStatus.WAITING_FOR_SELLER_VALIDATION);
        activeSaga2.setUpdatedAt(now);
        activeSaga2.setMessage("Waiting for seller");

        List<SagaState> activeSagas = Arrays.asList(activeSaga1, activeSaga2);

        when(sagaStateRepository.findAllByBuyerIdExcludingFailedAndCompleted(USER_ID)).thenReturn(activeSagas);

        // Act & Assert
        mockMvc.perform(get("/api/booking/getActiveSagas")
                        .header("Authorization", VALID_JWT)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sagaStateList").isArray())
                .andExpect(jsonPath("$.sagaStateList.length()").value(2))
                // Verify content of first  saga DTO
                .andExpect(jsonPath("$.sagaStateList[0].message").value("Saga started"))
                .andExpect(jsonPath("$.sagaStateList[0].parkingId").value("parkingA"))
                .andExpect(jsonPath("$.sagaStateList[0].status").value("STARTED"))
                // Verify content of second saga DTO
                .andExpect(jsonPath("$.sagaStateList[1].message").value("Waiting for seller"))
                .andExpect(jsonPath("$.sagaStateList[1].parkingId").value("parkingB"))
                .andExpect(jsonPath("$.sagaStateList[1].status").value("WAITING_FOR_SELLER_VALIDATION"));

        verify(jwtUtilities, times(1)).extractClaim(eq(VALID_JWT.substring(7)), any(Function.class));
        verify(sagaStateRepository, times(1)).findAllByBuyerIdExcludingFailedAndCompleted(USER_ID);
    }

    @Test
    @DisplayName("getActiveSagas should return empty list if no active sagas for user")
    void getActiveSagas_EmptyList() throws Exception {
        // Arrange
        mockJwtExtractionSuccess();

        when(sagaStateRepository.findAllByBuyerIdExcludingFailedAndCompleted(USER_ID)).thenReturn(new ArrayList<>());

        // Act & Assert
        mockMvc.perform(get("/api/booking/getActiveSagas")
                        .header("Authorization", VALID_JWT)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sagaStateList").isArray())
                .andExpect(jsonPath("$.sagaStateList").isEmpty());

        verify(jwtUtilities, times(1)).extractClaim(eq(VALID_JWT.substring(7)), any(Function.class));
        verify(sagaStateRepository, times(1)).findAllByBuyerIdExcludingFailedAndCompleted(USER_ID);
    }

    @Test
    @DisplayName("getActiveSagas should return Unauthorized for invalid JWT")
    void getActiveSagas_InvalidJwt() throws Exception {
        // Arrange
        doThrow(new RuntimeException("Invalid JWT")).when(jwtUtilities).extractClaim(anyString(), any(Function.class));

        // Act & Assert
        mockMvc.perform(get("/api/booking/getActiveSagas")
                        .header("Authorization", "Bearer invalid-jwt")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnauthorized())
                .andExpect(result -> {
                    String responseBody = result.getResponse().getContentAsString();
                    assert responseBody.contains("Token jwt non valido");
                });

        verify(jwtUtilities, times(1)).extractClaim(anyString(), any(Function.class));
        verify(sagaStateRepository, never()).findAllByBuyerIdExcludingFailedAndCompleted(anyString());
    }

    //------------------------------------------------------------------------------------------------------------------

    @Test
    @DisplayName("startSaga should handle invalid input with Bad Request")
    void startSaga_InvalidInput() throws Exception {
        String invalidJson = "{\"buyerId\": \"buyer123\", \"parkingId\": \"parking456\", \"amount\": \"not-a-number\"}";

        mockMvc.perform(post("/api/booking/startSaga")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());

        verify(sagaStateRepository, never()).save(any(SagaState.class));
        verify(rabbitTemplate, never()).convertAndSend(anyString(), anyString(), any(AllocateTokenCommand.class));
    }
}