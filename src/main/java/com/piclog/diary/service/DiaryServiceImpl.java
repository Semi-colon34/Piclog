package com.piclog.diary.service;

import com.piclog.diary.domain.entity.Diary;
import com.piclog.diary.domain.entity.User;
import com.piclog.diary.domain.dto.DiaryRequestDto;
import com.piclog.diary.domain.dto.DiaryResponseDto;
import com.piclog.diary.exception.DiaryNotFoundException;
import com.piclog.diary.repository.DiaryRepository;
import com.piclog.diary.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class DiaryServiceImpl implements DiaryService{

    private final DiaryRepository diaryRepository;
    private final UserRepository userRepository;

    public DiaryServiceImpl(DiaryRepository diaryRepository, UserRepository userRepository) {
        this.diaryRepository = diaryRepository;
        this.userRepository = userRepository;
    }

    @Override
    public DiaryResponseDto createDiary(DiaryRequestDto requestDto) {
        Diary diary = new Diary();
        diary.setTitle(requestDto.getTitle());
        diary.setContent(requestDto.getContent());
        diary.setDate(requestDto.getDate());

        User user = userRepository.findById(requestDto.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));
        diary.setUser(user);

        Diary saved =diaryRepository.save(diary);
        return new DiaryResponseDto(saved);
    }

    @Override
    public DiaryResponseDto getDiary(Long id) {
        Diary diary = diaryRepository.findById(id)
                .orElseThrow(() -> new DiaryNotFoundException("Diary not found"));
        return new DiaryResponseDto(diary);
    }

    @Override
    public List<DiaryResponseDto> getDiariesByUser(String userId) {

        List<Diary> diaries = diaryRepository.findAllByUser_IdOrderByDateDesc(userId);

        return diaries.stream()
                .map(DiaryResponseDto::new)
                .collect(Collectors.toList());
    }

    @Override
    public DiaryResponseDto updateDiary(Long id, DiaryRequestDto requestDto) {
        Diary diary = diaryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Diary not found"));

        diary.setTitle(requestDto.getTitle());
        diary.setContent(requestDto.getContent());
        diary.setDate(requestDto.getDate());

        Diary saved = diaryRepository.save(diary);
        return new DiaryResponseDto(saved);
    }

    @Override
    public void deleteDiary(Long id) {
        diaryRepository.deleteById(id);
    }

}