package com.applaud.fitbite.model;

import jakarta.persistence.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

@Entity
@Table(name = "users_credentials")

public class User implements UserDetails {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;
    @Column(unique = false, nullable = false)
    private String username;
    @Column(unique = false, nullable = false)
    private String email;
    @Column(nullable = false)
    private String password;

    @Column(name = "verification_link")
    private String verificationLink;
    @Column(name = "verification_expiration")
    private LocalDateTime verificationLinkExpiresAt;
    private boolean enabled;


    //constructor for creating an unverified user
    public User(String username, String email, String password) {
        this.username = username;
        this.email = email;
        this.password = password;
    }

    public User() {
    }


    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    @Override
    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of();
    }

    @Override
    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setVerificationLink(String verificationLink) {
        this.verificationLink = verificationLink;
    }

    public LocalDateTime getVerificationLinkExpiresAt() {
        return verificationLinkExpiresAt;
    }

    public void setVerificationLinkExpiresAt(LocalDateTime verificationLinkExpiresAt) {
        this.verificationLinkExpiresAt = verificationLinkExpiresAt;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }

    public String getVerificationLink() {
        return verificationLink;
    }

}
