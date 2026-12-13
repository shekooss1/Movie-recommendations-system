package com.movieapp.dto;

import com.movieapp.entity.Movie;

public record MovieDto(Long id, Integer modelIdx, String title, Integer year,
                       String genres, String posterUrl) {
    public static MovieDto from(Movie m) {
        return new MovieDto(m.getId(), m.getModelIdx(), m.getTitle(), m.getYear(),
                m.getGenres(), m.getPosterUrl());
    }
}
