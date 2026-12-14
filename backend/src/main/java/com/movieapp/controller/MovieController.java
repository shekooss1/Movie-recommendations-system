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
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Integer fromYear,
            @RequestParam(required = false) Integer toYear,
            @RequestParam(required = false) String genre,
            @PageableDefault(size = 20, sort = "popularityRank") Pageable pageable) {
        return new PagedModel<>(movies.search(clean(search), fromYear, toYear, clean(genre), pageable));
    }

    @GetMapping("/{id}")
    public MovieDto one(@PathVariable Long id) {
        return movies.byId(id);
    }

    private String clean(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
