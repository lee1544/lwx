package com.example.lwx.dto;

import lombok.Data;

import java.util.List;

/** 今日学习单词表（家长查看）：今日新学 + 以前学过今天复习，两个 tab */
@Data
public class TodayWordsVO {
    /** 今日新学词数 */
    private int newWordCount;
    /** 今日新学词 */
    private List<WordItem> words;
    /** 以前学过、今日复习词数 */
    private int oldWordCount;
    /** 以前学过、今日复习词 */
    private List<WordItem> oldWords;

    @Data
    public static class WordItem {
        private Long wordId;
        private String english;
        private String chinese;
        private String phonetic;
        /** 今日涉及题型，如 选择题/拼写 */
        private String modeNames;
        private int correctCount;
        private int wrongCount;
        /** 今日是否已掌握 */
        private boolean mastered;
    }
}
