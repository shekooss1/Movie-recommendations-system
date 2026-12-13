package com.movieapp.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "movies")
public class Movie {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "model_idx")
    private Integer modelIdx;
    private String title;
    private Integer year;
    private String genres;
    @Column(name = "popularity_rank")
    private Integer popularityRank;
    @Column(name = "poster_url")
    private String posterUrl;

    protected Movie() {}

    public Movie(Integer modelIdx, String title, Integer year, String genres,
                 Integer popularityRank, String posterUrl) {
        this.modelIdx = modelIdx;
        this.title = title;
        this.year = year;
        this.genres = genres;
        this.popularityRank = popularityRank;
        this.posterUrl = posterUrl;
    }

    public Long getId() { return id; }
    public Integer getModelIdx() { return modelIdx; }
    public String getTitle() { return title; }
    public Integer getYear() { return year; }
    public String getGenres() { return genres; }
    public String getPosterUrl() { return posterUrl; }
    public void setPosterUrl(String posterUrl) { this.posterUrl = posterUrl; }
}
