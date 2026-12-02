package it.unisalento.pas2425.reviewservice.restcontrollers;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import it.unisalento.pas2425.reviewservice.domain.Review;
import it.unisalento.pas2425.reviewservice.dto.ReviewDto;
import it.unisalento.pas2425.reviewservice.dto.ReviewListDTO;
import it.unisalento.pas2425.reviewservice.repositories.ReviewRepository;
import it.unisalento.pas2425.reviewservice.security.JwtUtilities;
import it.unisalento.pas2425.reviewservice.security.SecurityConstants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/api/review")
public class ReviewRestController {

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    JwtUtilities jwtUtilities;


    //per separare la logica di ritorno del dto, dalla scelta  sul tipo di lista che devo recuperare
    public ReviewListDTO getReviews(List<Review> reviews) {

        List<ReviewDto> list = new ArrayList<ReviewDto>();

        for(Review r: reviews){
            ReviewDto reviewDto = new ReviewDto();
            reviewDto.setUserReviewedId(r.getUserReviewedId());
            reviewDto.setComment(r.getComment());
            reviewDto.setDate(r.getDate());
            reviewDto.setAuthorId(r.getAuthorId());
            reviewDto.setScore(r.getScore());
            reviewDto.setAuthorUsername(r.getAuthorUsername());



            list.add(reviewDto);
        }


        ReviewListDTO listDTO = new ReviewListDTO();
        listDTO.setReviews(list);

        return listDTO;

    }

    @GetMapping("/getWritten")
    public ResponseEntity<?> getAllWrittenReviews(@RequestHeader("Authorization") String jwtToken) {

        String jwt = jwtToken.startsWith("Bearer ") ? jwtToken.substring(7) : jwtToken;
        String userIdFromToken;
        //User non valido
        try {
            userIdFromToken = jwtUtilities.extractClaim(jwt, claims -> claims.get("userId", String.class));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Token non valido");
        }


        List<Review> reviews = reviewRepository.findByAuthorId(userIdFromToken);

        ReviewListDTO reviewListDTO = getReviews(reviews);

        return ResponseEntity.ok(reviewListDTO);

    }


    @GetMapping("/getReceived/{userReviewedId}")
    public ResponseEntity<?> getAllReceivedReviews(@PathVariable String userReviewedId) {


        List<Review> reviews = reviewRepository.findByUserReviewedId(userReviewedId);

        ReviewListDTO reviewListDTO = getReviews(reviews);

        return ResponseEntity.ok(reviewListDTO);

    }

    @PostMapping("/makeReview")
    public ResponseEntity<?> makeReview(@RequestBody ReviewDto reviewDto,@RequestHeader("Authorization") String jwtToken) {

       //qui decido di non usare l'id dell'utente, ma il suo username

        Review review = new Review();
        review.setAuthorId(reviewDto.getAuthorId());
        review.setUserReviewedId(reviewDto.getUserReviewedId());
        review.setComment(reviewDto.getComment());
        review.setDate(new Date());
        review.setScore(reviewDto.getScore());
        review.setAuthorUsername(reviewDto.getAuthorUsername());
        reviewRepository.save(review);

        return ResponseEntity.ok("Review created successfully");
    }

}
