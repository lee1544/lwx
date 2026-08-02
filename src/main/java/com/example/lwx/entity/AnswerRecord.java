package com.example.lwx.entity;

import lombok.Data;

import javax.persistence.*;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "answer_record", indexes = {
        @Index(name = "idx_answer_user_time", columnList = "user_id,answered_at")
})
public class AnswerRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "word_id", nullable = false)
    private Long wordId;
    @Column(name = "user_id", nullable = false)
    private Long userId = 1L;
    @Enumerated(EnumType.STRING)
    @Column(length = 16, nullable = false)
    private StudyMode mode;
    @Column(nullable = false)
    private Boolean correct;
    @Column(name = "answered_at")
    private LocalDateTime answeredAt;
}
