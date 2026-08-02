package com.example.lwx.entity;

import lombok.Data;

import javax.persistence.*;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "word", indexes = {
        @Index(name = "idx_word_scope", columnList = "grade,semester,unit")
})
public class Word {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    /** 年级：4/5/6 */
    private Integer grade;
    /** 学期：1=上册 2=下册 */
    private Integer semester;
    /** 单元号 */
    private Integer unit;
    @Column(length = 64, nullable = false)
    private String english;
    @Column(length = 128, nullable = false)
    private String chinese;
    @Column(length = 64)
    private String phonetic;
    /** 例句（二期 AI 生成预留） */
    @Column(length = 255)
    private String example;
    private LocalDateTime createdAt;
}
