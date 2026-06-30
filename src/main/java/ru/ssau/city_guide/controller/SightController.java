package ru.ssau.city_guide.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.ssau.city_guide.dto.*;
import ru.ssau.city_guide.service.SightService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/sights")
public class SightController {

    private final SightService sightService;

    public SightController(SightService sightService) {
        this.sightService = sightService;
    }

    @GetMapping
    public List<SightDto> getSightsInRadius(
            @RequestParam double lat,
            @RequestParam double lon,
            @RequestParam double radius,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Double minRating,
            @RequestParam(defaultValue = "10") int limit
    ) {
        return sightService.findSightsInRadius(lat, lon, radius, category, minRating, limit);
    }

    @GetMapping("/{id}")
    public ResponseEntity<SightDetailsDto> getSightDetails(@PathVariable Long id) {
        try {
            SightDetailsDto details = sightService.getSightDetails(id);
            return ResponseEntity.ok(details);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    @GetMapping("/{id}/reviews")
    public ResponseEntity<List<ReviewDto>> getSightReviews(@PathVariable Long id) {
        try {
            List<ReviewDto> reviews = sightService.getReviewsForSight(id);
            return ResponseEntity.ok(reviews);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    @PostMapping("/{id}/ratings")
    public ResponseEntity<Void> addRating(@PathVariable Long id, @Valid @RequestBody RatingRequest request) {
        try {
            sightService.addRating(id, request.getRating());
            return ResponseEntity.status(HttpStatus.CREATED).build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    @PostMapping("/{id}/reviews")
    public ResponseEntity<Void> addReview(@PathVariable Long id, @Valid @RequestBody ReviewRequest request) {
        try {
            sightService.addReview(id, request.getText(), request.getRating());
            return ResponseEntity.status(HttpStatus.CREATED).build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }
}
