package ru.ssau.city_guide.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ru.ssau.city_guide.model.Sight;

import java.util.List;

@Repository
public interface SightRepository extends JpaRepository<Sight, Long> {

    @Query(value = "SELECT * FROM find_sights_in_radius(:lat, :lon, :radius)", nativeQuery = true)
    List<SightDistanceProjection> findSightsInRadiusNative(
            @Param("lat") double lat, 
            @Param("lon") double lon, 
            @Param("radius") double radius
    );
}
