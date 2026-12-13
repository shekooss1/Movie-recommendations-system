package com.movieapp.auth;

import com.movieapp.exception.UnauthorizedException;
import com.movieapp.service.AuthService;
import jakarta.servlet.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AuthInterceptor implements HandlerInterceptor {
    private final AuthService auth;

    public AuthInterceptor(AuthService auth) { this.auth = auth; }

    @Override
    public boolean preHandle(HttpServletRequest req, HttpServletResponse res, Object handler) {
        if (req.getMethod().equals("OPTIONS")) return true;

        String header = req.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            var userId = auth.findUserId(header.substring(7));
            if (userId.isPresent()) {
                req.setAttribute("userId", userId.get());
                return true;
            }
        }
        if (req.getMethod().equals("GET") && req.getRequestURI().startsWith("/api/movies")) return true;

        throw new UnauthorizedException("Please log in");
    }
}
