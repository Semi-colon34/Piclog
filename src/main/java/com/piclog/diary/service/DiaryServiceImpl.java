package com.piclog.diary.service;

import com.piclog.diary.domain.entity.Diary;
import com.piclog.diary.domain.entity.User;
import com.piclog.diary.domain.dto.DiaryRequestDto;
import com.piclog.diary.domain.dto.DiaryResponseDto;
import com.piclog.diary.exception.DiaryNotFoundException;
import com.piclog.diary.repository.DiaryRepository;
import com.piclog.diary.repository.UserRepository;
import com.piclog.diary.security.jwt.JwtTokenProvider;
import com.piclog.diary.exception.DuplicateResourceException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class DiaryServiceImpl implements DiaryService {

    private final DiaryRepository diaryRepository;
    private final UserRepository userRepository;
    private final JwtTokenProvider jwtTokenProvider;

    public DiaryServiceImpl(DiaryRepository diaryRepository,
                            UserRepository userRepository,
                            JwtTokenProvider jwtTokenProvider) {
        this.diaryRepository = diaryRepository;
        this.userRepository = userRepository;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    // 토큰 추출
    private String extractToken(String token) {
        if (token == null) {
            throw new RuntimeException("Token is null");
        }
        return token.startsWith("Bearer ")
                ? token.substring(7)
                : token;
    }

    // 본인 소유 다이어리 조회
    private Diary findOwnedDiary(Long id, String token) {
        String userId = jwtTokenProvider.getUserId(extractToken(token));

        return diaryRepository.findByIdAndUser_Id(id, userId)
                .orElseThrow(() ->
                        new DiaryNotFoundException("Diary not found"));
    }

    // 다이어리 생성
    @Override
    public DiaryResponseDto createDiary(DiaryRequestDto requestDto, String token) {

        String userId = jwtTokenProvider.getUserId(extractToken(token));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (diaryRepository.findByUser_IdAndDate(userId, requestDto.getDate()).isPresent()) {
            throw new DuplicateResourceException(
                "DUPLICATE_DIARY",
                "해당 날짜에 이미 작성한 일기가 있습니다."
            );
        }

        Diary diary = new Diary();
        diary.setTitle(requestDto.getTitle());
        diary.setContent(requestDto.getContent());
        diary.setDate(requestDto.getDate());
        diary.setUser(user);

        return new DiaryResponseDto(diaryRepository.save(diary));
    }

    // 다이어리 단일 조회
    @Override
    public DiaryResponseDto getDiary(Long id, String token) {

        Diary diary = findOwnedDiary(id, token);

        return new DiaryResponseDto(diary);
    }

    // 유저 다이어리 목록 조회
    @Override
    public List<DiaryResponseDto> getDiariesByUser(String token) {

        String userId = jwtTokenProvider.getUserId(extractToken(token));

        return diaryRepository.findAllByUser_IdOrderByDateDesc(userId)
                .stream()
                .map(DiaryResponseDto::new)
                .collect(Collectors.toList());
    }

    // 다이어리 수정
    @Override
    public DiaryResponseDto updateDiary(Long id,
                                        DiaryRequestDto requestDto,
                                        String token) {

        String userId = jwtTokenProvider.getUserId(extractToken(token));

        diaryRepository.findByUser_IdAndDate(userId, requestDto.getDate())
                .filter(existingDiary -> existingDiary.getId() != id)
                .ifPresent(existingDiary -> {
                    throw new DuplicateResourceException(
                            "DUPLICATE_DIARY",
                            "해당 날짜에 이미 작성한 일기가 있습니다."
                    );
                });

        Diary diary = findOwnedDiary(id, token);

        diary.setTitle(requestDto.getTitle());
        diary.setContent(requestDto.getContent());
        diary.setDate(requestDto.getDate());

        return new DiaryResponseDto(diaryRepository.save(diary));
    }

    // 다이어리 삭제
    @Override
    public void deleteDiary(Long id, String token) {

        Diary diary = findOwnedDiary(id, token);

        diaryRepository.delete(diary);
    }
}