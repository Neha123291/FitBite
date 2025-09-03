package com.applaud.fitbite.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Data
public class UserProfile {

    @Id
    @Column(name = "user_id", nullable = false)
    private Long userId;

    @OneToOne
    @MapsId
    @JoinColumn(name = "user_id", referencedColumnName = "id", nullable = false)
    private User user;

    @Column(name = "banner_id")
    private String bannerId;

    @Column(name = "date_of_birth")
    private LocalDateTime dateOfBirth;

    @Column(name = "full_name", nullable = false)
    private String fullName;

    @Column(name = "gender")
    private String gender;

    @Column(name = "height_cm")
    private Double heightCm;

    @Column(name = "profile_image")
    private String profileImage = "Avatar1";

    @Column(name = "weight_lbs")
    private Double weightLbs;

    @Column(name = "email", nullable = false)
    private String email;
}
