package ru.ssau.city_guide.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.ssau.city_guide.dto.*;
import ru.ssau.city_guide.model.Review;
import ru.ssau.city_guide.model.Sight;
import ru.ssau.city_guide.repository.ReviewRepository;
import ru.ssau.city_guide.repository.SightDistanceProjection;
import ru.ssau.city_guide.repository.SightRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.OptionalDouble;
import java.util.stream.Collectors;

@Service
public class SightService {

    private final SightRepository sightRepository;
    private final ReviewRepository reviewRepository;

    public SightService(SightRepository sightRepository, ReviewRepository reviewRepository) {
        this.sightRepository = sightRepository;
        this.reviewRepository = reviewRepository;
    }

    @Transactional(readOnly = true)
    public List<SightDto> findSightsInRadius(double lat, double lon, double radius, String category, Double minRating, int limit) {
        List<SightDistanceProjection> projections = sightRepository.findSightsInRadiusNative(lat, lon, radius);

        List<SightDto> result = new ArrayList<>();

        for (SightDistanceProjection proj : projections) {
            if (category != null && !category.isEmpty() && !proj.getCategory().equalsIgnoreCase(category)) {
                continue;
            }

            Sight sight = sightRepository.findById(proj.getId()).orElse(null);
            if (sight == null) continue;

            double averageRating = calculateAverageRating(sight.getReviews());

            if (minRating != null && averageRating < minRating) {
                continue;
            }

            SightDto dto = new SightDto();
            dto.setId(proj.getId());
            dto.setName(proj.getName());
            dto.setCategory(proj.getCategory());
            dto.setLatitude(proj.getLatitude());
            dto.setLongitude(proj.getLongitude());
            dto.setAverageRating(Math.round(averageRating * 100.0) / 100.0);
            
            result.add(dto);

            if (result.size() >= limit) {
                break;
            }
        }

        return result;
    }

    @Transactional(readOnly = true)
    public SightDetailsDto getSightDetails(Long id) {
        Sight sight = sightRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Sight not found"));
        
        SightDetailsDto dto = new SightDetailsDto();
        dto.setId(sight.getId());
        dto.setName(sight.getName());
        dto.setCategory(sight.getCategory());
        dto.setLatitude(sight.getLatitude());
        dto.setLongitude(sight.getLongitude());
        
        List<Review> reviews = sight.getReviews();
        dto.setAverageRating(Math.round(calculateAverageRating(reviews) * 100.0) / 100.0);
        dto.setReviewsCount(reviews.size());
        
        return dto;
    }

    @Transactional(readOnly = true)
    public List<ReviewDto> getReviewsForSight(Long id) {
        if (!sightRepository.existsById(id)) {
            throw new IllegalArgumentException("Sight not found");
        }
        return reviewRepository.findBySightIdOrderByCreatedAtDesc(id)
                .stream()
                .map(this::mapToReviewDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public void addRating(Long id, Integer rating) {
        Sight sight = sightRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Sight not found"));
        Review review = new Review();
        review.setSight(sight);
        review.setRating(rating);
        reviewRepository.save(review);
    }

    @Transactional
    public void addReview(Long id, String text, Integer rating) {
        Sight sight = sightRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Sight not found"));
        Review review = new Review();
        review.setSight(sight);
        review.setText(text);
        review.setRating(rating);
        reviewRepository.save(review);
    }

    private double calculateAverageRating(List<Review> reviews) {
        if (reviews == null || reviews.isEmpty()) {
            return 0.0;
        }
        OptionalDouble average = reviews.stream()
                .mapToInt(Review::getRating)
                .average();
        return average.isPresent() ? average.getAsDouble() : 0.0;
    }
    
    private ReviewDto mapToReviewDto(Review review) {
        ReviewDto dto = new ReviewDto();
        dto.setId(review.getId());
        dto.setText(review.getText());
        dto.setRating(review.getRating());
        dto.setCreatedAt(review.getCreatedAt());
        return dto;
    }
}
