package com.piclog.diary.repository;

import com.piclog.diary.domain.entity.Diary;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface DiaryRepository extends JpaRepository<Diary, Long> {
    List<Diary> findAllByUser_IdOrderByDateDesc(String userId);
    Optional<Diary> findByUser_IdAndDate(String userId, LocalDate date);
    Optional<Diary> findByIdAndUser_Id(Long id, String userId);

    String user_Id(String userId);
}