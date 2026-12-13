package com.movieapp.repository;

import com.movieapp.entity.Session;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SessionRepository extends JpaRepository<Session, String> {
    void deleteByUserId(Long userId);
}
