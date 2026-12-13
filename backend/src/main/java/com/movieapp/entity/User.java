package com.movieapp.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String username;

    @Column(name = "password_hash")
    private String passwordHash;

    @Column(name = "gender_i")
    private Integer genderI;

    @Column(name = "age_i")
    private Integer ageI;

    @Column(name = "occ_i")
    private Integer occI;

    private String role = "USER";

    protected User() {}

    public User(String username, String passwordHash, Integer genderI, Integer ageI, Integer occI) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.genderI = genderI;
        this.ageI = ageI;
        this.occI = occI;
    }

    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getPasswordHash() { return passwordHash; }
    public Integer getGenderI() { return genderI; }
    public Integer getAgeI() { return ageI; }
    public Integer getOccI() { return occI; }
    public String getRole() { return role; }
    public void makeAdmin(String newPasswordHash) { this.role = "ADMIN"; this.passwordHash = newPasswordHash; }
}
