package com.movieapp.dto;

import jakarta.validation.constraints.*;

public record RegisterRequest(
        @NotBlank @Size(min = 3, max = 50) String username,
        @NotBlank @Size(min = 8, max = 72) String password,
        @NotNull @Min(0) Integer genderI,
        @NotNull @Min(0) Integer ageI,
        @NotNull @Min(0) Integer occI) {}
