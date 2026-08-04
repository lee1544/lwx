package com.example.lwx.repository;

import com.example.lwx.entity.StudyDuration;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface StudyDurationRepository extends JpaRepository<StudyDuration, Long> {
    Optional<StudyDuration> findByUserIdAndStudyDateAndCategory(Long userId, LocalDate studyDate, String category);
    List<StudyDuration> findByUserIdAndStudyDateBetween(Long userId, LocalDate start, LocalDate end);
}
