package com.piclog.diary.service;

import com.piclog.diary.domain.dto.DiaryRequestDto;
import com.piclog.diary.domain.dto.DiaryResponseDto;

import java.time.LocalDate;
import java.util.List;

public interface DiaryService {

    DiaryResponseDto createDiary(DiaryRequestDto requestDto);

    List<DiaryResponseDto> getDiariesByDate(String userId, LocalDate date);

    DiaryResponseDto updateDiary (Long id, DiaryRequestDto requestDto);

    void deleteDiary(Long id);
}