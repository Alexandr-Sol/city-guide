package ru.ssau.city_guide.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "reviews")
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sight_id", nullable = false)
    private Sight sight;
    
    @Column(columnDefinition = "TEXT")
    private String text;
    
    @Column(nullable = false)
    private Integer rating;
    
    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    public Review() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public Sight getSight() { return sight; }
    public void setSight(Sight sight) { this.sight = sight; }
    
    public String getText() { return text; }
    public void setText(String text) { this.text = text; }
    
    public Integer getRating() { return rating; }
    public void setRating(Integer rating) { this.rating = rating; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
