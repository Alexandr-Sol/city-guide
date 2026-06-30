CREATE TABLE sights (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR NOT NULL,
    category VARCHAR NOT NULL,
    latitude DOUBLE PRECISION NOT NULL,
    longitude DOUBLE PRECISION NOT NULL
);

CREATE TABLE reviews (
    id BIGSERIAL PRIMARY KEY,
    sight_id BIGINT NOT NULL,
    text TEXT,
    rating INTEGER NOT NULL CHECK (rating >= 1 AND rating <= 5),
    created_at TIMESTAMP DEFAULT current_timestamp,
    CONSTRAINT fk_sight FOREIGN KEY (sight_id) REFERENCES sights(id) ON DELETE CASCADE
);

CREATE INDEX idx_sights_latitude ON sights(latitude);
CREATE INDEX idx_sights_longitude ON sights(longitude);
