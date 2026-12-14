package com.movieapp.repository;

import java.util.Collection;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.movieapp.entity.Movie;

public interface MovieRepository extends JpaRepository<Movie, Long> {
    List<Movie> findByModelIdxIn(Collection<Integer> modelIdx);
    List<Movie> findAllByOrderByPopularityRank(org.springframework.data.domain.Limit limit);

    @Query("""
            SELECT m FROM Movie m
            WHERE (:search IS NULL OR LOWER(m.title) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%')))
              AND (:fromYear IS NULL OR m.year >= :fromYear)
              AND (:toYear IS NULL OR m.year <= :toYear)
              AND (:genre IS NULL OR CONCAT('|', m.genres, '|') LIKE CONCAT('%|', CONCAT(CAST(:genre AS string), '|%')))
            """)
    Page<Movie> search(
            @Param("search") String search,
            @Param("fromYear") Integer fromYear,
            @Param("toYear") Integer toYear,
            @Param("genre") String genre,
            Pageable pageable);
}