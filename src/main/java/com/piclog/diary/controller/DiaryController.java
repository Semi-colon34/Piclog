package com.piclog.diary.controller;

import com.piclog.diary.domain.dto.DiaryRequestDto;
import com.piclog.diary.domain.dto.DiaryResponseDto;
import com.piclog.diary.service.DiaryService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("diaries")
public class DiaryController {

    private final DiaryService diaryService;

    public DiaryController(DiaryService diaryService) { this.diaryService = diaryService; }

    //다이어리 작성
    @PostMapping
    public DiaryResponseDto createDiary(@RequestBody DiaryRequestDto requestDto) {
        return diaryService.createDiary(requestDto);
    }

    //단일 다이어리 조회
    @GetMapping("/{id}")
    public DiaryResponseDto getDiary(@PathVariable Long id) {
        return diaryService.getDiary(id);
    }

    //유저별 다이어리 조회
    @GetMapping(params = "userId")
    public List<DiaryResponseDto> getDiariesByUser(@RequestParam String userId) {
        return diaryService.getDiariesByUser(userId);
    }

    //다이어리 수정
    @PutMapping("/{id}")
    public DiaryResponseDto updateDiary(
            @PathVariable Long id,
            @RequestBody DiaryRequestDto requestDto) {

        return diaryService.updateDiary(id, requestDto);
    }

    //다이어리 삭제
    @DeleteMapping("/{id}")
    public void deleteDiary(@PathVariable Long id) {
        diaryService.deleteDiary(id);
    }
}