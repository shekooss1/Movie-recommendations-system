package com.movieapp.dto;

public record AdminReview(Long id, String username, String movie, String text, Double fakeScore, String status) {}
