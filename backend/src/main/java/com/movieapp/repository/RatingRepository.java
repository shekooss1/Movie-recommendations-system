package com.movieapp.repository;

import com.movieapp.entity.Movie;
import java.util.List;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.data.repository.Repository;

public interface RatingRepository extends Repository<Movie, Long> {
    @Modifying
    @Query(value = "INSERT INTO ratings (user_id, movie_id, stars) VALUES (:userId, :movieId, :stars) "
            + "ON CONFLICT (user_id, movie_id) DO UPDATE SET stars = EXCLUDED.stars, updated_at = now()",
            nativeQuery = true)
    void save(@Param("userId") Long userId, @Param("movieId") Long movieId, @Param("stars") int stars);

    @Modifying
    @Query(value = "DELETE FROM ratings WHERE user_id = :userId AND movie_id = :movieId", nativeQuery = true)
    void remove(@Param("userId") Long userId, @Param("movieId") Long movieId);

    @Query(value = "SELECT stars FROM ratings WHERE user_id = :userId AND movie_id = :movieId", nativeQuery = true)
    List<Integer> mine(@Param("userId") Long userId, @Param("movieId") Long movieId);

    @Query(value = "SELECT AVG(stars) FROM ratings WHERE movie_id = :movieId", nativeQuery = true)
    Double average(@Param("movieId") Long movieId);

    @Query(value = "SELECT COUNT(*) FROM ratings WHERE movie_id = :movieId", nativeQuery = true)
    long count(@Param("movieId") Long movieId);
}
