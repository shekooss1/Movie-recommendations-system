package com.movieapp.auth;

import jakarta.servlet.http.HttpServletRequest;

public final class CurrentUser {
    private CurrentUser() {}

    public static Long id(HttpServletRequest request) {
        return (Long) request.getAttribute("userId");
    }
}
