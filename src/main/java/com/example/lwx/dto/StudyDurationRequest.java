package com.example.lwx.dto;

import lombok.Data;

@Data
public class StudyDurationRequest {
    /** 本次上报的活跃学习秒数 */
    private int seconds;
    /** 分类：word=背单词，math=数学；为空默认 word */
    private String category = "word";
}
