package com.movieapp.controller;

import com.movieapp.dto.AdminReview;
import com.movieapp.dto.MovieDto;
import com.movieapp.exception.NotFoundException;
import com.movieapp.repository.ReviewRepository;
import com.movieapp.service.MovieService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

/** Protected by AdminInterceptor. */
@RestController
@RequestMapping("/api/admin")
public class AdminController {
    public record PosterRequest(
            @NotBlank @Size(max = 500) @Pattern(regexp = "https://\\S+") String posterUrl) {}

    private final ReviewRepository reviews;
    private final MovieService movies;

    public AdminController(ReviewRepository reviews, MovieService movies) {
        this.reviews = reviews;
        this.movies = movies;
    }

    @GetMapping("/reviews")
    public PagedModel<AdminReview> list(
            @RequestParam(defaultValue = "PENDING") String status,
            @RequestParam(defaultValue = "0") int page) {
        return new PagedModel<>(reviews.findByStatus(status, PageRequest.of(Math.max(page, 0), 20)));
    }

    @PostMapping("/reviews/{id}/approve")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Transactional
    public void approve(@PathVariable Long id) { setStatus(id, "PUBLISH"); }

    @PostMapping("/reviews/{id}/reject")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Transactional
    public void reject(@PathVariable Long id) { setStatus(id, "REJECTED"); }

    @PutMapping("/movies/{id}/poster")
    public MovieDto poster(@PathVariable Long id, @Valid @RequestBody PosterRequest body) {
        return movies.setPoster(id, body.posterUrl());
    }

    private void setStatus(Long id, String status) {
        reviews.findById(id).orElseThrow(() -> new NotFoundException("Review not found")).setStatus(status);
    }
}
