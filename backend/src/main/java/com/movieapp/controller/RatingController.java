package com.movieapp.controller;

import com.movieapp.auth.CurrentUser;
import com.movieapp.exception.NotFoundException;
import com.movieapp.repository.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/movies/{movieId}/rating")
public class RatingController {
    public record RatingRequest(@NotNull @Min(1) @Max(5) Integer stars) {}
    public record RatingSummary(Integer mine, Double average, long count) {}

    private final RatingRepository ratings;
    private final MovieRepository movies;

    public RatingController(RatingRepository ratings, MovieRepository movies) {
        this.ratings = ratings;
        this.movies = movies;
    }

    @GetMapping
    public RatingSummary get(@PathVariable Long movieId, HttpServletRequest request) {
        Long userId = CurrentUser.id(request);   // null for visitors
        Integer mine = userId == null ? null
                : ratings.mine(userId, movieId).stream().findFirst().orElse(null);
        return new RatingSummary(mine, ratings.average(movieId), ratings.count(movieId));
    }

    @PutMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Transactional
    public void rate(@PathVariable Long movieId, @Valid @RequestBody RatingRequest body,
                     HttpServletRequest request) {
        if (!movies.existsById(movieId)) throw new NotFoundException("Movie not found");
        ratings.save(CurrentUser.id(request), movieId, body.stars());
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Transactional
    public void remove(@PathVariable Long movieId, HttpServletRequest request) {
        ratings.remove(CurrentUser.id(request), movieId);
    }
}
