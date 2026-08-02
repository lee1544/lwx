package com.example.lwx.dto;

import lombok.Data;

import java.util.List;

/** 今日复习队列 */
@Data
public class ReviewVO {
    /** 截断到每日上限后的数量 */
    private int count;
    private List<ReviewWord> words;

    @Data
    public static class ReviewWord {
        private Long wordId;
        private String english;
        private String chinese;
        private String phonetic;
    }
}
