package ru.ssau.city_guide.repository;

public interface SightDistanceProjection {
    Long getId();
    String getName();
    String getCategory();
    Double getLatitude();
    Double getLongitude();
    Double getDistance();
}
