package com.movieapp.repository;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.movieapp.entity.Movie;

public interface LikeRepository extends JpaRepository<Movie, Long> {
    @Modifying
    @Query(
        value = "INSERT INTO likes (user_id, movie_id) VALUES (:userId, :movieId) "
              + "ON CONFLICT (user_id, movie_id) DO NOTHING",
        nativeQuery = true
    )
    void add(@Param("userId") Long userId, @Param("movieId") Long movieId);

    @Modifying
    @Query(
        value = "DELETE FROM likes WHERE user_id = :userId AND movie_id = :movieId",
        nativeQuery = true
    )
    void remove(@Param("userId") Long userId, @Param("movieId") Long movieId);

    @Query(
        // positives = liked (and not rated) or rated 4-5 stars, like the training data (rating >= 4)
        value = "SELECT m.model_idx FROM ("
              + "  SELECT movie_id, created_at AS at FROM likes WHERE user_id = :userId "
              + "    AND movie_id NOT IN (SELECT movie_id FROM ratings WHERE user_id = :userId) "
              + "  UNION ALL "
              + "  SELECT movie_id, updated_at AS at FROM ratings WHERE user_id = :userId AND stars >= 4"
              + ") x JOIN movies m ON m.id = x.movie_id "
              + "ORDER BY x.at DESC",
        nativeQuery = true
    )
    List<Integer> latestModelIdx(@Param("userId") Long userId, Pageable pageable);

    @Query(
        value = "SELECT l.movie_id FROM likes l "
              + "WHERE l.user_id = :userId "
              + "ORDER BY l.created_at DESC",
        nativeQuery = true
    )
    List<Long> movieIdsOf(@Param("userId") Long userId);

    @Query(
        value = "SELECT m.model_idx FROM movies m WHERE m.id IN ("
              + "SELECT movie_id FROM likes WHERE user_id = :userId "
              + "UNION SELECT movie_id FROM ratings WHERE user_id = :userId)",
        nativeQuery = true
    )
    List<Integer> seenModelIdx(@Param("userId") Long userId);
}
