package com.movieapp.service;

import com.movieapp.exception.NotFoundException;
import com.movieapp.repository.LikeRepository;
import com.movieapp.repository.MovieRepository;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LikeService {
    public static final int HISTORY_SIZE = 30;

    private final LikeRepository likes;
    private final MovieRepository movies;

    public LikeService(LikeRepository likes, MovieRepository movies) {
        this.likes = likes;
        this.movies = movies;
    }

    @Transactional
    public void like(Long userId, Long movieId) {
        if (!movies.existsById(movieId)) throw new NotFoundException("Movie not found");
        likes.add(userId, movieId);
    }

    @Transactional
    public void unlike(Long userId, Long movieId) {
        likes.remove(userId, movieId);
    }

    /** Last 30 liked movies as modelIdx, oldest first (the order the model expects). */
    @Transactional(readOnly = true)
    public List<Integer> lastModelIdx(Long userId) {
        List<Integer> list = new ArrayList<>(likes.latestModelIdx(userId, PageRequest.of(0, HISTORY_SIZE)));
        Collections.reverse(list);
        return list;
    }

    /** Everything the user already liked or rated. */
    @Transactional(readOnly = true)
    public List<Integer> seenModelIdx(Long userId) {
        return likes.seenModelIdx(userId);
    }

    /** All liked movie ids (database ids) - the frontend uses this to draw the hearts. */
    @Transactional(readOnly = true)
    public List<Long> likedMovieIds(Long userId) {
        return likes.movieIdsOf(userId);
    }
}
