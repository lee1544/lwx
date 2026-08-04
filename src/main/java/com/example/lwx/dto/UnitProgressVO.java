package com.example.lwx.dto;

import lombok.Data;

@Data
public class UnitProgressVO {
    private Integer grade;
    private Integer semester;
    private Integer unit;
    private long totalWords;
    private long masteredWords;
    /** 本单元累计答题数 */
    private long totalAnswers;
    /** 本单元累计答对数 */
    private long correctAnswers;
    /** 正确率 0-100；没有答题记录时为 -1（前端显示为 -） */
    private int accuracy = -1;
}
