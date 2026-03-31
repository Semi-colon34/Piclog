package com.piclog.diary.domain.entity;

import jakarta.persistence.*;
import com.piclog.diary.domain.entity.Diary;

@Entity
@Table(name="picture")
public class Picture {

    @Id
    public String diaryKey;
}