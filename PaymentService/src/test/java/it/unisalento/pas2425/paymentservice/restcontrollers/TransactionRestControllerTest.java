package it.unisalento.pas2425.paymentservice.restcontrollers;

import it.unisalento.pas2425.paymentservice.configuration.RabbitConfig;
import it.unisalento.pas2425.paymentservice.domain.*;
import it.unisalento.pas2425.paymentservice.dto.TransactionDTO;
import it.unisalento.pas2425.paymentservice.dto.TransactionListDTO;
import it.unisalento.pas2425.paymentservice.repositories.CardRepository;
import it.unisalento.pas2425.paymentservice.repositories.PaymentConfigurationRepository;
import it.unisalento.pas2425.paymentservice.repositories.TransactionRepository;
import it.unisalento.pas2425.paymentservice.security.JwtUtilities;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TransactionRestControllerTest {

    private TransactionRestController controller;
    private JwtUtilities jwtUtilities;
    private CardRepository cardRepository;
    private TransactionRepository transactionRepository;
    private PaymentConfigurationRepository paymentConfigurationRepository;
    private RabbitTemplate rabbitTemplate;

    private final String jwt = "Bearer test.jwt.token";
    private final String userId = "user123";

    @BeforeEach
    void setUp() {
        controller = new TransactionRestController();
        jwtUtilities = mock(JwtUtilities.class);
        cardRepository = mock(CardRepository.class);
        transactionRepository = mock(TransactionRepository.class);
        paymentConfigurationRepository = mock(PaymentConfigurationRepository.class);
        rabbitTemplate = mock(RabbitTemplate.class);

        setField(controller, "jwtUtilities", jwtUtilities);
        setField(controller, "cardRepository", cardRepository);
        setField(controller, "transactionRepository", transactionRepository);
        setField(controller, "paymentConfigurationRepository", paymentConfigurationRepository);
        setField(controller, "rabbitTemplate", rabbitTemplate);

        when(jwtUtilities.extractClaim(anyString(), any())).thenReturn(userId);
    }

    private void setField(Object target, String fieldName, Object value) {
        try {
            var field = target.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            field.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    @DisplayName("GET /get - return empty list when no user transactions")
    void getAllTransactions_Empty() {
        when(transactionRepository.findByUserIdAndPurposeNot(userId, PaymentPurpose.ADMIN_PROFIT))
                .thenReturn(Collections.emptyList());

        ResponseEntity<?> response = controller.getAll(jwt);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody() instanceof TransactionListDTO);

        TransactionListDTO result = (TransactionListDTO) response.getBody();
        assertNotNull(result.getTransactionList());
        assertTrue(result.getTransactionList().isEmpty());
    }

    @Test
    @DisplayName("GET /get/{id} - transaction not found")
    void getTransaction_NotFound() {
        when(transactionRepository.findByUserIdAndId(userId, "trans123"))
                .thenReturn(Optional.empty());

        ResponseEntity<?> response = controller.getTransaction("trans123", jwt);

        assertEquals(404, response.getStatusCodeValue());
    }

    @Test
    @DisplayName("POST /addFunds - user has no cards")
    void addFunds_UserHasNoCards() {
        when(cardRepository.findByUserId(userId)).thenReturn(Collections.emptyList());

        TransactionDTO dto = new TransactionDTO();
        dto.setCardId("card123");
        dto.setAmount(100.0);

        ResponseEntity<?> response = controller.addFunds(dto, jwt);
        assertEquals(404, response.getStatusCodeValue());
        assertEquals("User has no cards", response.getBody());
    }

    @Test
    @DisplayName("POST /withdraw - success")
    void withdraw_Success() {
        TransactionDTO dto = new TransactionDTO();
        dto.setCardId("card123");
        dto.setAmount(50.0);

        Card card = new Card();
        card.setId("card123");
        card.setUserId(userId);

        when(cardRepository.findByUserId(userId)).thenReturn(List.of(card));
        when(cardRepository.findById("card123")).thenReturn(Optional.of(card));
        when(transactionRepository.save(any())).thenAnswer(invocation -> {
            Transaction t = invocation.getArgument(0);
            t.setId("trans999");
            return t;
        });

        ResponseEntity<?> response = controller.withdraw(dto, jwt);

        assertEquals(200, response.getStatusCodeValue());
        TransactionDTO returned = (TransactionDTO) response.getBody();
        assertEquals("trans999", returned.getId());

        verify(rabbitTemplate).convertAndSend(eq(RabbitConfig.PAYMENT_COMMAND_QUEUE_NAME), any(Object.class));    }
}