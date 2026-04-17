package com.piclog.diary.domain.dto.auth;

public class SignupRequestDto {

    private String id;
    private String email;
    private String pwd;

    public SignupRequestDto() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPwd() { return pwd; }
    public void setPwd(String pwd) { this.pwd = pwd; }
}