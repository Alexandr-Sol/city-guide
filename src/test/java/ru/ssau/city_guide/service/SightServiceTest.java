package ru.ssau.city_guide.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.ssau.city_guide.dto.SightDetailsDto;
import ru.ssau.city_guide.dto.SightDto;
import ru.ssau.city_guide.model.Review;
import ru.ssau.city_guide.model.Sight;
import ru.ssau.city_guide.repository.ReviewRepository;
import ru.ssau.city_guide.repository.SightDistanceProjection;
import ru.ssau.city_guide.repository.SightRepository;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class SightServiceTest {

    @Mock
    private SightRepository sightRepository;

    @Mock
    private ReviewRepository reviewRepository;

    @InjectMocks
    private SightService sightService;

    private Sight testSight1;
    private Sight testSight2;

    @BeforeEach
    void setUp() {
        testSight1 = new Sight();
        testSight1.setId(1L);
        testSight1.setName("Park");
        testSight1.setCategory("Parks");
        testSight1.setLatitude(50.0);
        testSight1.setLongitude(50.0);

        Review r1 = new Review(); r1.setRating(5);
        Review r2 = new Review(); r2.setRating(4);
        testSight1.setReviews(Arrays.asList(r1, r2)); // средняя оценка = 4.5

        testSight2 = new Sight();
        testSight2.setId(2L);
        testSight2.setName("Museum");
        testSight2.setCategory("Museums");
        testSight2.setLatitude(51.0);
        testSight2.setLongitude(51.0);

        Review r3 = new Review(); r3.setRating(2);
        testSight2.setReviews(List.of(r3)); // средняя оценка = 2.0
    }

    @Test
    void testCalculateAverageRatingAndGetDetails() {
        when(sightRepository.findById(1L)).thenReturn(Optional.of(testSight1));

        SightDetailsDto details = sightService.getSightDetails(1L);

        assertThat(details.getAverageRating()).isEqualTo(4.5);
        assertThat(details.getReviewsCount()).isEqualTo(2);
    }

    @Test
    void testFilterByCategoryAndRating() {
        SightDistanceProjection p1 = createProjection(1L, "Park", "Parks", 50.0, 50.0, 1.0);
        SightDistanceProjection p2 = createProjection(2L, "Museum", "Museums", 51.0, 51.0, 2.0);

        when(sightRepository.findSightsInRadiusNative(anyDouble(), anyDouble(), anyDouble()))
                .thenReturn(Arrays.asList(p1, p2));
        when(sightRepository.findById(1L)).thenReturn(Optional.of(testSight1));
        when(sightRepository.findById(2L)).thenReturn(Optional.of(testSight2));

        // Проверка фильтрации по категории
        List<SightDto> filteredByCategory = sightService.findSightsInRadius(50.0, 50.0, 10.0, "Parks", null, 10);
        assertThat(filteredByCategory).hasSize(1);
        assertThat(filteredByCategory.get(0).getId()).isEqualTo(1L);

        // Проверка фильтрации по минимальной оценке
        List<SightDto> filteredByRating = sightService.findSightsInRadius(50.0, 50.0, 10.0, null, 4.0, 10);
        assertThat(filteredByRating).hasSize(1);
        assertThat(filteredByRating.get(0).getId()).isEqualTo(1L); // У парка средняя оценка 4.5, у музея 2.0

        // Проверка комбинированной фильтрации
        List<SightDto> filteredByBothEmpty = sightService.findSightsInRadius(50.0, 50.0, 10.0, "Museums", 4.0, 10);
        assertThat(filteredByBothEmpty).isEmpty();
    }

    private SightDistanceProjection createProjection(Long id, String name, String category, Double lat, Double lon, Double distance) {
        return new SightDistanceProjection() {
            @Override public Long getId() { return id; }
            @Override public String getName() { return name; }
            @Override public String getCategory() { return category; }
            @Override public Double getLatitude() { return lat; }
            @Override public Double getLongitude() { return lon; }
            @Override public Double getDistance() { return distance; }
        };
    }
}
