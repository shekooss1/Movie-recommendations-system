package com.movieapp.config;

import com.movieapp.entity.Movie;
import com.movieapp.repository.MovieRepository;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import org.apache.commons.csv.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

@Component
public class CatalogLoader implements CommandLineRunner {
    private final MovieRepository movies;

    public CatalogLoader(MovieRepository movies) { this.movies = movies; }

    private void fillMissingPosters() throws Exception {
        var missing = movies.findAll().stream().filter(m -> m.getPosterUrl() == null)
                .collect(Collectors.toMap(Movie::getModelIdx, m -> m));
        if (missing.isEmpty()) return;
        var format = CSVFormat.DEFAULT.builder().setHeader().setSkipHeaderRecord(true).get();
        List<Movie> changed = new ArrayList<>();
        try (var reader = new InputStreamReader(
                     new ClassPathResource("catalog.csv").getInputStream(), StandardCharsets.UTF_8);
             var parser = format.parse(reader)) {
            for (CSVRecord r : parser) {
                Movie m = missing.get(Integer.valueOf(r.get("modelIdx")));
                if (m != null && !r.get("posterUrl").isBlank()) {
                    m.setPosterUrl(r.get("posterUrl"));
                    changed.add(m);
                }
            }
        }
        movies.saveAll(changed);
    }

    @Override
    public void run(String... args) throws Exception {
        if (movies.count() > 0) { fillMissingPosters(); return; }

        var format = CSVFormat.DEFAULT.builder()
                .setHeader().setSkipHeaderRecord(true).get();

        try (var reader = new InputStreamReader(
                     new ClassPathResource("catalog.csv").getInputStream(), StandardCharsets.UTF_8);
             var parser = format.parse(reader)) {
            List<Movie> batch = new ArrayList<>();
            for (CSVRecord r : parser) {
                String poster = r.get("posterUrl");
                batch.add(new Movie(
                        Integer.valueOf(r.get("modelIdx")),
                        r.get("title"),
                        Integer.valueOf(r.get("year")),
                        r.get("genres"),
                        Integer.valueOf(r.get("popularityRank")),
                        poster.isBlank() ? null : poster));
            }
            movies.saveAll(batch);
        }
    }
}
