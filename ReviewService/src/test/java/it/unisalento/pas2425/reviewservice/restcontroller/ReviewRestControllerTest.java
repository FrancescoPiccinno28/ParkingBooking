package it.unisalento.pas2425.reviewservice.restcontroller;

import it.unisalento.pas2425.reviewservice.domain.Review;
import it.unisalento.pas2425.reviewservice.dto.ReviewDto;
import it.unisalento.pas2425.reviewservice.repositories.ReviewRepository;
import it.unisalento.pas2425.reviewservice.restcontrollers.ReviewRestController;
import it.unisalento.pas2425.reviewservice.security.JwtUtilities;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ReviewRestControllerTest {

    @InjectMocks
    private ReviewRestController controller;

    @Mock
    private ReviewRepository reviewRepository;

    @Mock
    private JwtUtilities jwtUtilities;

    private final String validJwt = "Bearer valid.token";
    private final String invalidJwt = "Bearer invalid.token";
    private final String userId = "user123";

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    @DisplayName("GET /getWritten - valid token")
    void getAllWrittenReviews_ValidToken() {
        when(jwtUtilities.extractClaim(anyString(), any())).thenReturn(userId);

        Review review = new Review();
        review.setAuthorId(userId);
        review.setUserReviewedId("user456");
        review.setComment("Nice!");
        review.setDate(new Date());
        review.setScore(5);
        review.setAuthorUsername("tester");

        when(reviewRepository.findByAuthorId(userId)).thenReturn(List.of(review));

        ResponseEntity<?> response = controller.getAllWrittenReviews(validJwt);

        assertEquals(HttpStatus.OK, response.getStatusCode());

        // Cast corretto al tipo previsto
        Object responseBody = response.getBody();
        assertNotNull(responseBody);
        assertTrue(responseBody instanceof it.unisalento.pas2425.reviewservice.dto.ReviewListDTO);

        var dto = (it.unisalento.pas2425.reviewservice.dto.ReviewListDTO) responseBody;

        assertEquals(1, dto.getReviews().size());
        assertEquals("Nice!", dto.getReviews().get(0).getComment());
        assertEquals("tester", dto.getReviews().get(0).getAuthorUsername());
    }

    @Test
    @DisplayName("GET /getWritten - invalid token")
    void getAllWrittenReviews_InvalidToken() {
        when(jwtUtilities.extractClaim(anyString(), any())).thenThrow(new RuntimeException("Invalid token"));

        ResponseEntity<?> response = controller.getAllWrittenReviews(invalidJwt);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertEquals("Token non valido", response.getBody());
    }

    @Test
    @DisplayName("GET /getReceived/{userReviewedId} - valid user")
    void getAllReceivedReviews() {
        Review review = new Review();
        review.setUserReviewedId("reviewedUser");
        review.setComment("Great!");
        review.setScore(4);
        review.setDate(new Date());
        review.setAuthorId("auth1");
        review.setAuthorUsername("authUser");

        when(reviewRepository.findByUserReviewedId("reviewedUser")).thenReturn(List.of(review));

        ResponseEntity<?> response = controller.getAllReceivedReviews("reviewedUser");

        assertEquals(HttpStatus.OK, response.getStatusCode());

        Object body = response.getBody();
        assertNotNull(body);
        assertTrue(body instanceof it.unisalento.pas2425.reviewservice.dto.ReviewListDTO);

        var dto = (it.unisalento.pas2425.reviewservice.dto.ReviewListDTO) body;
        assertEquals(1, dto.getReviews().size());
        assertEquals("Great!", dto.getReviews().get(0).getComment());
        assertEquals("authUser", dto.getReviews().get(0).getAuthorUsername());
    }

    @Test
    @DisplayName("POST /makeReview - success")
    void makeReview_Success() {
        ReviewDto dto = new ReviewDto();
        dto.setAuthorId("auth1");
        dto.setAuthorUsername("tester");
        dto.setUserReviewedId("reviewedUser");
        dto.setComment("Excellent!");
        dto.setScore(5);

        ResponseEntity<?> response = controller.makeReview(dto, validJwt);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Review created successfully", response.getBody());
        verify(reviewRepository).save(any(Review.class));
    }
}