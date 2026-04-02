package com.piclog.diary.domain.dto;

import java.time.LocalDate;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class DiaryRequestDto {

    @NotNull private String userId;      // 작성자 ID
    @NotNull private LocalDate date;     // 작성일
    @Size(max = 200) private String title;       // 제목
    private String content;     // 내용

    public DiaryRequestDto() {}

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
}