package com.movieapp.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.movieapp.auth.CurrentUser;
import com.movieapp.service.LikeService;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api")
public class LikeController {
    private final LikeService likes;

    public LikeController(LikeService likes) { this.likes = likes; }

    @PostMapping("/movies/{id}/like")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void like(@PathVariable Long id, HttpServletRequest request) {
        likes.like(CurrentUser.id(request), id);
    }

    @DeleteMapping("/movies/{id}/like")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unlike(@PathVariable Long id, HttpServletRequest request) {
        likes.unlike(CurrentUser.id(request), id);
    }

    /** last 30 liked movies as modelIdx, oldest first */
    @GetMapping("/me/likes")
    public List<Integer> myLikes(HttpServletRequest request) {
        return likes.lastModelIdx(CurrentUser.id(request));
    }

    /** every liked movie id (database ids), for the heart buttons */
    @GetMapping("/me/liked-movie-ids")
    public List<Long> myLikedIds(HttpServletRequest request) {
        return likes.likedMovieIds(CurrentUser.id(request));
    }
}
