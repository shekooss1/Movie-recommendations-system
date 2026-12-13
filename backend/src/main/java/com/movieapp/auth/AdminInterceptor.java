package com.movieapp.auth;

import com.movieapp.exception.ForbiddenException;
import com.movieapp.service.AuthService;
import jakarta.servlet.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/** Runs after AuthInterceptor on /api/admin/** only. */
@Component
public class AdminInterceptor implements HandlerInterceptor {
    private final AuthService auth;

    public AdminInterceptor(AuthService auth) { this.auth = auth; }

    @Override
    public boolean preHandle(HttpServletRequest req, HttpServletResponse res, Object handler) {
        if (req.getMethod().equals("OPTIONS")) return true;
        Long userId = CurrentUser.id(req);
        if (userId == null || !"ADMIN".equals(auth.me(userId).role())) {
            throw new ForbiddenException("Admins only");
        }
        return true;
    }
}
