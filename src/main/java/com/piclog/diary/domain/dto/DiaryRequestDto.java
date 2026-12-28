package com.piclog.diary.domain.dto;

import java.time.LocalDate;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class DiaryRequestDto {

    @NotNull(message = "작성일은 필수입니다.")
    private LocalDate date;

    @Size(max = 200, message = "제목은 200자 이하여야 합니다.")
    private String title;

    private String content;

    public DiaryRequestDto() {}

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
}