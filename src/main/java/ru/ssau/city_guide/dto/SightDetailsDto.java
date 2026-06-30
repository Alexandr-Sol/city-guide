package ru.ssau.city_guide.dto;

public class SightDetailsDto extends SightDto {
    private Integer reviewsCount;

    public Integer getReviewsCount() { return reviewsCount; }
    public void setReviewsCount(Integer reviewsCount) { this.reviewsCount = reviewsCount; }
}
