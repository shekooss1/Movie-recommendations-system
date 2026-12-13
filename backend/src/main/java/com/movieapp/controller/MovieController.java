package com.movieapp.controller;

import com.movieapp.dto.MovieDto;
import com.movieapp.service.MovieService;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/movies")
public class MovieController {
    private final MovieService movies;

    public MovieController(MovieService movies) { this.movies = movies; }

    @GetMapping
    public PagedModel<MovieDto> list(
            @PageableDefault(size = 20, sort = "popularityRank") Pageable pageable) {
        return new PagedModel<>(movies.page(pageable));
    }

    @GetMapping("/{id}")
    public MovieDto one(@PathVariable Long id) {
        return movies.byId(id);
    }
}
