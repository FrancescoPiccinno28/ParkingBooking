package it.unisalento.pas2425.reviewservice.dto;

import java.util.Date;

public class ReviewDto {


    private Integer score; //stelle da 1 a 5

    private String comment;

    private String authorId;

    private String userReviewedId;

    private String authorUsername;

    private Date date;


    public String getAuthorUsername() {
        return authorUsername;
    }

    public void setAuthorUsername(String authorUsername) {
        this.authorUsername = authorUsername;
    }

    public Integer getScore() {
        return score;
    }

    public void setScore(Integer score) {
        this.score = score;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public String getAuthorId() {
        return authorId;
    }

    public void setAuthorId(String authorId) {
        this.authorId = authorId;
    }

    public String getUserReviewedId() {
        return userReviewedId;
    }

    public void setUserReviewedId(String userReviewedId) {
        this.userReviewedId = userReviewedId;
    }

    public Date getDate() {
        return date;
    }

    public void setDate(Date date) {
        this.date = date;
    }
}
