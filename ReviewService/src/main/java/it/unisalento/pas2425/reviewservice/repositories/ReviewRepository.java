package it.unisalento.pas2425.reviewservice.repositories;

import it.unisalento.pas2425.reviewservice.domain.Review;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface ReviewRepository extends MongoRepository<Review, String> {

    List<Review> findByAuthorId (String authorId);

    List<Review> findByUserReviewedId (String userReviewedId);

}
