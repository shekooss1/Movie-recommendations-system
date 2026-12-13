package com.movieapp.entity;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.PrePersist;

@Entity
@Table(name = "reviews")
public class Review {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id")
    private Long userId;

    @Column(name = "movie_id")
    private Long movieId;

    private String text;

    @Column(name = "fake_score")
    private Double fakeScore;

    private String status;

    @Column(name = "created_at")
    private Instant createdAt;

    protected Review() {}

    public Review(Long userId, Long movieId, String text, Double fakeScore, String status) {
        this.userId = userId;
        this.movieId = movieId;
        this.text = text;
        this.fakeScore = fakeScore;
        this.status = status;
    }

    @PrePersist
    void setCreatedAtIfMissing() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }

    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public Long getMovieId() { return movieId; }
    public String getText() { return text; }
    public Double getFakeScore() { return fakeScore; }
    public String getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
    public void setStatus(String status) { this.status = status; }
}
