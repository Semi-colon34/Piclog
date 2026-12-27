package com.piclog.diary.service;

import com.piclog.diary.domain.dto.DiaryRequestDto;
import com.piclog.diary.domain.dto.DiaryResponseDto;

import java.time.LocalDate;
import java.util.List;

public interface DiaryService {

    DiaryResponseDto createDiary(DiaryRequestDto requestDto, String token);

    List<DiaryResponseDto> getDiariesByUser(String token);

    DiaryResponseDto getDiary(Long id, String token);

    DiaryResponseDto updateDiary(Long id, DiaryRequestDto requestDto, String token);

    void deleteDiary(Long id, String token);
}