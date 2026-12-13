package com.movieapp.repository;

import com.movieapp.dto.AdminReview;
import com.movieapp.dto.ReviewDto;
import com.movieapp.entity.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    @Query(value = """
            select new com.movieapp.dto.AdminReview(
                r.id, u.username, m.title, r.text, r.fakeScore, r.status)
            from Review r, User u, Movie m
            where u.id = r.userId and m.id = r.movieId and r.status = :status
            order by r.createdAt desc
            """,
            countQuery = "select count(r) from Review r where r.status = :status")
    Page<AdminReview> findByStatus(@Param("status") String status, Pageable pageable);

    // everyone sees PUBLISH reviews; an author also sees their own PENDING/BLOCK ones
    @Query(value = """
            select new com.movieapp.dto.ReviewDto(r.id, u.username, r.text, r.createdAt, r.status)
            from Review r, User u
            where u.id = r.userId and r.movieId = :movieId
              and (r.status = 'PUBLISH' or r.userId = :viewerId)
            order by r.createdAt desc
            """,
            countQuery = """
            select count(r) from Review r
            where r.movieId = :movieId and (r.status = 'PUBLISH' or r.userId = :viewerId)
            """)
    Page<ReviewDto> findVisible(@Param("movieId") Long movieId,
                                @Param("viewerId") Long viewerId,
                                Pageable pageable);
}
