CREATE OR REPLACE FUNCTION find_sights_in_radius(
    user_lat DOUBLE PRECISION,
    user_lon DOUBLE PRECISION,
    radius_km DOUBLE PRECISION
)
RETURNS TABLE (
    id BIGINT,
    name VARCHAR,
    category VARCHAR,
    latitude DOUBLE PRECISION,
    longitude DOUBLE PRECISION,
    distance DOUBLE PRECISION
) AS $$
DECLARE
    delta_lat DOUBLE PRECISION;
    delta_lon DOUBLE PRECISION;
    min_lat DOUBLE PRECISION;
    max_lat DOUBLE PRECISION;
    min_lon DOUBLE PRECISION;
    max_lon DOUBLE PRECISION;
BEGIN
    -- Расчет дельты градусов
    delta_lat := radius_km / 111.1;
    delta_lon := radius_km / (111.1 * cos(radians(user_lat)));

    min_lat := user_lat - delta_lat;
    max_lat := user_lat + delta_lat;
    min_lon := user_lon - delta_lon;
    max_lon := user_lon + delta_lon;

    RETURN QUERY
    SELECT 
        s.id, s.name, s.category, s.latitude, s.longitude,
        (6371 * acos(
            cos(radians(user_lat)) * cos(radians(s.latitude)) * cos(radians(s.longitude) - radians(user_lon)) + 
            sin(radians(user_lat)) * sin(radians(s.latitude))
        )) AS calculated_distance
    FROM sights s
    WHERE 
        s.latitude BETWEEN min_lat AND max_lat
        AND s.longitude BETWEEN min_lon AND max_lon
        AND (6371 * acos(
            cos(radians(user_lat)) * cos(radians(s.latitude)) * cos(radians(s.longitude) - radians(user_lon)) + 
            sin(radians(user_lat)) * sin(radians(s.latitude))
        )) <= radius_km
    ORDER BY calculated_distance ASC;
END;
$$ LANGUAGE plpgsql;
