package com.movieapp.dto;

import java.time.Instant;

public record ReviewDto(Long id, String username, String text, Instant createdAt, String status) {}
