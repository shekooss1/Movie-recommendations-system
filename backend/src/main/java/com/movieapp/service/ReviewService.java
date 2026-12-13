package com.movieapp.service;

import com.movieapp.client.ModelClient;
import com.movieapp.dto.ReviewCreated;
import com.movieapp.dto.ReviewDto;
import com.movieapp.entity.Review;
import com.movieapp.exception.NotFoundException;
import com.movieapp.repository.MovieRepository;
import com.movieapp.repository.ReviewRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class ReviewService {
    private final ReviewRepository reviews;
    private final MovieRepository movies;
    private final ModelClient model;

    public ReviewService(ReviewRepository reviews, MovieRepository movies, ModelClient model) {
        this.reviews = reviews;
        this.movies = movies;
        this.model = model;
    }

    public ReviewCreated create(Long userId, Long movieId, String text) {
        requireMovie(movieId);
        var result = model.check(text);          // score + PUBLISH/PENDING/BLOCK (or PENDING fallback)
        var saved = reviews.save(new Review(userId, movieId, text, result.score(), result.decision()));
        return new ReviewCreated(saved.getId(), saved.getStatus(), result.reason());
    }

    /** viewerId = logged-in user, or null for visitors (they only see PUBLISH reviews). */
    public Page<ReviewDto> visible(Long movieId, Long viewerId, Pageable pageable) {
        requireMovie(movieId);
        return reviews.findVisible(movieId, viewerId == null ? -1L : viewerId, pageable);
    }

    private void requireMovie(Long movieId) {
        if (!movies.existsById(movieId)) throw new NotFoundException("Movie not found");
    }
}
