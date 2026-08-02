package com.example.lwx.entity;

import lombok.Data;

import javax.persistence.*;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "wrong_book", uniqueConstraints = {
        @UniqueConstraint(name = "uk_wrong_word_user", columnNames = {"word_id", "user_id"})
})
public class WrongBook {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "word_id", nullable = false)
    private Long wordId;
    @Column(name = "user_id", nullable = false)
    private Long userId = 1L;
    private Integer wrongCount = 0;
    /** 入本后连续答对次数，达到 3 次自动消灭 */
    private Integer streakCorrect = 0;
    private Boolean resolved = false;
    private LocalDateTime lastWrongAt;
    /** 消灭时间（resolved=true 时生效），再答错会清空 */
    private LocalDateTime resolvedAt;
}
