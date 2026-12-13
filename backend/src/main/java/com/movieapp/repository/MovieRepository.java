package com.movieapp.repository;

import com.movieapp.entity.Movie;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MovieRepository extends JpaRepository<Movie, Long> {
    List<Movie> findByModelIdxIn(Collection<Integer> modelIdx);
    List<Movie> findAllByOrderByPopularityRank(org.springframework.data.domain.Limit limit);
}
