package it.unisalento.pas2425.paymentservice.restcontrollers;

import com.fasterxml.jackson.databind.ObjectMapper;
import it.unisalento.pas2425.paymentservice.domain.Card;
import it.unisalento.pas2425.paymentservice.dto.CardDTO;
import it.unisalento.pas2425.paymentservice.repositories.CardRepository;
import it.unisalento.pas2425.paymentservice.security.JwtUtilities;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CardRestControllerTest {

    private CardRepository cardRepository;
    private JwtUtilities jwtUtilities;
    private CardRestController cardRestController;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private final String jwt = "Bearer test.jwt.token";
    private final String userId = "user123";

    @BeforeEach
    void setUp() {
        cardRepository = mock(CardRepository.class);
        jwtUtilities = mock(JwtUtilities.class);
        cardRestController = new CardRestController();
        setField(cardRestController, "cardRepository", cardRepository);
        setField(cardRestController, "jwtUtilities", jwtUtilities);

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
    @DisplayName("GET /get/{id} - success")
    void getCardSuccess() {
        Card card = new Card();
        card.setId("card1");
        card.setUserId(userId);

        when(cardRepository.findById("card1")).thenReturn(Optional.of(card));

        CardDTO result = (CardDTO) cardRestController.getCard("card1", jwt).getBody();

        assertNotNull(result);
        assertEquals("card1", result.getId());
        assertEquals(userId, result.getUserId());
    }

    @Test
    @DisplayName("GET /get/{id} - not authorized")
    void getCardForbidden() {
        Card card = new Card();
        card.setId("card1");
        card.setUserId("otherUser"); // non coincide con userId estratto dal token

        when(cardRepository.findById("card1")).thenReturn(Optional.of(card));

        var response = cardRestController.getCard("card1", jwt);

        assertEquals(403, response.getStatusCodeValue());

    }

    @Test
    @DisplayName("POST /add - card already exists")
    void addCardConflict() {
        CardDTO dto = new CardDTO();
        dto.setMaskedNumber("****1234");
        dto.setCardType("VISA");
        dto.setExpiryDate("12/24");
        dto.setCvv("123");

        when(cardRepository.findByCardIdentifier(anyString())).thenReturn(Optional.of(new Card()));

        var response = cardRestController.addCard(jwt,dto);

        assertEquals(409, response.getStatusCodeValue());
    }

    @Test
    @DisplayName("GET /getPreferred - not found")
    void getPreferredCardNotFound() {
        when(cardRepository.findByUserIdAndIsPreferredTrue(userId)).thenReturn(Optional.empty());

        var response = cardRestController.getCard("card1", jwt);

        assertEquals(404, response.getStatusCodeValue());
    }

    @Test
    @DisplayName("DELETE /remove/{id} - success")
    void removeCardSuccess() {
        Card card = new Card();
        card.setId("card1");
        card.setUserId(userId);

        when(cardRepository.findById("card1")).thenReturn(Optional.of(card));
        when(cardRepository.findByUserId(userId)).thenReturn(Collections.singletonList(card));

        assertDoesNotThrow(() -> cardRestController.removeCard("card1", jwt));
        verify(cardRepository).deleteById("card1");
    }


}