package com.piclog.diary.domain.dto.auth;

public class LoginResponseDto {

    private String token;
    private String userId;
    private String email;

    public LoginResponseDto() {}

    public LoginResponseDto(String token, String userId, String email) {
        this.token = token;
        this.userId = userId;
        this.email = email;
    }

    public String getToken() { return token; }
    public String getUserId() { return userId; }
    public String getEmail() { return email; }

    public void setToken(String token) { this.token = token; }
    public void setUserId(String userId) { this.userId = userId; }
    public void setEmail(String email) { this.email = email; }
}
