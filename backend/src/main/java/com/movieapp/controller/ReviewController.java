package com.movieapp.controller;

import com.movieapp.auth.CurrentUser;
import com.movieapp.dto.CreateReviewRequest;
import com.movieapp.dto.ReviewCreated;
import com.movieapp.dto.ReviewDto;
import com.movieapp.service.ReviewService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/movies/{movieId}/reviews")
public class ReviewController {
    private final ReviewService reviews;

    public ReviewController(ReviewService reviews) { this.reviews = reviews; }

    @PostMapping
    public ReviewCreated create(@PathVariable Long movieId,
                                @Valid @RequestBody CreateReviewRequest body,
                                HttpServletRequest request) {
        return reviews.create(CurrentUser.id(request), movieId, body.text().trim());
    }

    @GetMapping
    public PagedModel<ReviewDto> list(@PathVariable Long movieId,
                                      @PageableDefault(size = 20) Pageable pageable,
                                      HttpServletRequest request) {
        // newest-first is fixed in the query; cap page size at 50
        var page = PageRequest.of(pageable.getPageNumber(), Math.min(pageable.getPageSize(), 50));
        return new PagedModel<>(reviews.visible(movieId, CurrentUser.id(request), page));
    }
}
