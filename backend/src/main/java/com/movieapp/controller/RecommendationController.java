package com.movieapp.controller;

import com.movieapp.auth.CurrentUser;
import com.movieapp.client.ModelClient;
import com.movieapp.dto.MovieDto;
import com.movieapp.service.*;
import jakarta.servlet.http.HttpServletRequest;
import java.util.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/recommendations")
public class RecommendationController {
    private static final int SIZE = 12;

    private final AuthService auth;
    private final LikeService likes;
    private final MovieService movies;
    private final ModelClient model;

    public RecommendationController(AuthService auth, LikeService likes, MovieService movies, ModelClient model) {
        this.auth = auth;
        this.likes = likes;
        this.movies = movies;
        this.model = model;
    }

    @GetMapping
    public List<MovieDto> recommend(HttpServletRequest request) {
        Long userId = CurrentUser.id(request);
        var user = auth.me(userId);
        List<Integer> seen = likes.seenModelIdx(userId);

        List<Integer> ids = model.recommend(likes.lastModelIdx(userId), seen,
                user.genderI(), user.ageI(), user.occI(), SIZE);
        List<MovieDto> result = movies.byModelIdx(ids);
        // model service down or returned nothing: show popular movies instead of an error
        return result.isEmpty() ? movies.popular(new HashSet<>(seen), SIZE) : result;
    }
}
