package com.movieapp.service;

import com.movieapp.dto.MovieDto;
import com.movieapp.entity.Movie;
import com.movieapp.exception.NotFoundException;
import com.movieapp.repository.MovieRepository;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MovieService {
    private final MovieRepository movies;

    public MovieService(MovieRepository movies) { this.movies = movies; }

    public Page<MovieDto> page(Pageable pageable) {
        return search(null, null, null, null, pageable);
    }

    public Page<MovieDto> search(String title, Integer fromYear, Integer toYear, String genre, Pageable pageable) {
        return movies.search(title, fromYear, toYear, genre, pageable).map(MovieDto::from);
    }

    public MovieDto byId(Long id) {
        return movies.findById(id).map(MovieDto::from)
                .orElseThrow(() -> new NotFoundException("Movie not found"));
    }

    public List<MovieDto> popular(Set<Integer> exclude, int n) {
        return movies.findAllByOrderByPopularityRank(Limit.of(n + exclude.size())).stream()
                .filter(m -> !exclude.contains(m.getModelIdx()))
                .limit(n).map(MovieDto::from).toList();
    }

    @Transactional
    public MovieDto setPoster(Long id, String url) {
        Movie m = movies.findById(id).orElseThrow(() -> new NotFoundException("Movie not found"));
        m.setPosterUrl(url);
        return MovieDto.from(m);
    }

    // used by recommendations: keeps the order of the input list
    public List<MovieDto> byModelIdx(List<Integer> indexes) {
        Map<Integer, Movie> found = movies.findByModelIdxIn(indexes).stream()
                .collect(Collectors.toMap(Movie::getModelIdx, Function.identity()));
        return indexes.stream().map(found::get).filter(Objects::nonNull)
                .map(MovieDto::from).toList();
    }
}
