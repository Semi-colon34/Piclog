package com.piclog.diary.service;

import com.piclog.diary.domain.dto.DiaryRequestDto;
import com.piclog.diary.domain.dto.DiaryResponseDto;

public interface DiaryService {

    DiaryResponseDto createDiary(DiaryRequestDto requestDto);

    void deleteDiary(Long id);
}