package com.applaud.fitbite.responses;

public class LoginResponse {
    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    private long userId;

    public long getExpiresIn() {
        return expiresIn;
    }

    public void setExpiresIn(long expiresIn) {
        this.expiresIn = expiresIn;
    }

    private String token;
    private long expiresIn;

    public LoginResponse(String token, long expiresIn, long userId) {

        this.token = token;
        this.expiresIn = expiresIn;
        this.userId = userId;
    }
}