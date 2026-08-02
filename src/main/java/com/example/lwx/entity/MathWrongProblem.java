package com.example.lwx.entity;

import lombok.Data;

import javax.persistence.*;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "math_wrong_problem", uniqueConstraints = {
        @UniqueConstraint(name = "uk_math_wrong_problem_user", columnNames = {"problem", "user_id"})
})
public class MathWrongProblem {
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
    @Enumerated(EnumType.STRING)
    @Column(length = 16, nullable = false)
    private MathProblemType type;
    /** 难度 1-3 */
    private Integer level;
    private Integer wrongCount = 0;
    /** 入本后连续答对次数，达到 3 次自动消灭（与英语错词本一致） */
    private Integer streakCorrect = 0;
    private Boolean resolved = false;
    private LocalDateTime lastWrongAt;
    /** 消灭时间（resolved=true 时生效），再答错会清空 */
    private LocalDateTime resolvedAt;
}
