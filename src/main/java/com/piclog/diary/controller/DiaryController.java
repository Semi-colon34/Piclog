package com.piclog.diary.controller;

import com.piclog.diary.domain.dto.DiaryRequestDto;
import com.piclog.diary.domain.dto.DiaryResponseDto;
import com.piclog.diary.service.DiaryService;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/diaries")
public class DiaryController {

    private final DiaryService diaryService;

    public DiaryController(DiaryService diaryService) {
        this.diaryService = diaryService;
    }

    // 다이어리 생성
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DiaryResponseDto createDiary(
            @Valid @RequestBody DiaryRequestDto requestDto,
            @RequestHeader("Authorization") String token
    ) {
        return diaryService.createDiary(requestDto, token);
    }

    // 내 다이어리 조회
    @GetMapping("/me")
    public List<DiaryResponseDto> getDiariesByUser(
            @RequestHeader("Authorization") String token
    ) {
        return diaryService.getDiariesByUser(token);
    }

    // 다이어리 단일 조회
    @GetMapping("/{id}")
    public DiaryResponseDto getDiary(
        @PathVariable Long id,
        @RequestHeader("Authorization") String token
    ) {
        return diaryService.getDiary(id, token);
    }

    // 다이어리 수정
    @PutMapping("/{id}")
    public DiaryResponseDto updateDiary(
            @PathVariable Long id,
            @Valid @RequestBody DiaryRequestDto requestDto,
            @RequestHeader("Authorization") String token
    ) {
        return diaryService.updateDiary(id, requestDto, token);
    }

    // 다이어리 삭제
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteDiary(
            @PathVariable Long id,
            @RequestHeader("Authorization") String token
    ) {
        diaryService.deleteDiary(id, token);
    }
}