package it.unisalento.pas2425.reviewservice.dto;

import it.unisalento.pas2425.reviewservice.domain.Review;

import java.util.List;

public class ReviewListDTO {
    private List<ReviewDto> reviews;

    public List<ReviewDto> getReviews() {
        return reviews;
    }

    public void setReviews(List<ReviewDto> reviews) {
        this.reviews = reviews;
    }
}
