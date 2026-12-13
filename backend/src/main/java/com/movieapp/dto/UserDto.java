package com.movieapp.dto;

import com.movieapp.entity.User;

public record UserDto(Long id, String username, Integer genderI, Integer ageI, Integer occI, String role) {
    public static UserDto from(User u) {
        return new UserDto(u.getId(), u.getUsername(), u.getGenderI(), u.getAgeI(), u.getOccI(), u.getRole());
    }
}
