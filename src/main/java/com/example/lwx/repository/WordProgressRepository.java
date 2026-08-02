package com.example.lwx.repository;

import com.example.lwx.entity.ProgressStatus;
import com.example.lwx.entity.WordProgress;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface WordProgressRepository extends JpaRepository<WordProgress, Long> {
    Optional<WordProgress> findByWordIdAndUserId(Long wordId, Long userId);
    List<WordProgress> findByUserId(Long userId);
    /** 到期待复习的已掌握词 */
    List<WordProgress> findByUserIdAndStatusAndNextReviewDateLessThanEqual(Long userId, ProgressStatus status, LocalDate date);
    /** 无复习排期的已掌握词（含存量历史 review_round=null 与已毕业 round=4） */
    List<WordProgress> findByUserIdAndStatusAndNextReviewDateIsNull(Long userId, ProgressStatus status);
}
