package com.example.lwx.entity;

import lombok.Data;

import javax.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "word_progress", uniqueConstraints = {
        @UniqueConstraint(name = "uk_word_user", columnNames = {"word_id", "user_id"})
})
public class WordProgress {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "word_id", nullable = false)
    private Long wordId;
    /** 预留多用户，当前固定 1 */
    @Column(name = "user_id", nullable = false)
    private Long userId = 1L;
    @Enumerated(EnumType.STRING)
    @Column(length = 16, nullable = false)
    private ProgressStatus status = ProgressStatus.NEW;
    private Integer correctCount = 0;
    private Integer wrongCount = 0;
    /** 最近连续答对次数，用于 MASTERED 判定 */
    private Integer streakCorrect = 0;
    private LocalDateTime lastStudyAt;
    /** 已通过的复习轮次 0~4，配合 nextReviewDate 实现 3/7/15/30 天间隔复习 */
    private Integer reviewRound = 0;
    /** 下次复习到期日；null = 无需复习（未掌握或 4 轮毕业） */
    private LocalDate nextReviewDate;
}
