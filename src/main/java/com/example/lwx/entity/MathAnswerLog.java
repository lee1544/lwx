package com.example.lwx.entity;

import lombok.Data;

import javax.persistence.*;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "math_answer_log", indexes = {
        @Index(name = "idx_math_answer_user_time", columnList = "user_id,answered_at")
})
public class MathAnswerLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "user_id", nullable = false)
    private Long userId = 1L;
    /** 题面，如 0.25 × 4 */
    @Column(length = 64, nullable = false)
    private String problem;
    /** 正确答案（规范化字符串） */
    @Column(length = 32, nullable = false)
    private String answer;
    /** 孩子的作答 */
    @Column(length = 32)
    private String userAnswer;
    @Enumerated(EnumType.STRING)
    @Column(length = 16, nullable = false)
    private MathProblemType type;
    /** 难度 1-3 */
    private Integer level;
    @Column(nullable = false)
    private Boolean correct;
    @Column(name = "answered_at")
    private LocalDateTime answeredAt;
}
