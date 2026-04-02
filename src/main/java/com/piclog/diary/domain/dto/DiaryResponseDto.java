package com.piclog.diary.domain.dto;

import com.piclog.diary.domain.entity.Diary;
import java.time.LocalDate;

public class DiaryResponseDto {

    private Long id;
    private String userId;
    private LocalDate date;
    private String title;
    private String content;

    // Diary 엔티티를 받아 DTO로 변환
    public DiaryResponseDto(Diary diary) {
        this.id = diary.getId();
        this.userId = diary.getUser().getId(); // User 객체에서 ID 가져오기
        this.date = diary.getDate();
        this.title = diary.getTitle();
        this.content = diary.getContent();
    }

    // Getter / Setter
    public Long getId() { return id; }

    public String getUserId() { return userId; }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
}