package com.piclog.diary.domain.entity;

import jakarta.persistence.*;

@Entity
@Table(name="user")
public class User {

    @Id
    @Column(length = 20)
    private String id;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    private String pwd;


    public User() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPwd() { return pwd; }
    public void setPwd (String pwd) { this.pwd = pwd; }
}