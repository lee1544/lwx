package com.example.lwx.dto;

import lombok.Data;

import java.util.List;

@Data
public class QuizQuestionVO {
    /** 正确答案单词ID（提交答题时回传） */
    private Long wordId;
    /** choice 模式题干英文；listening 模式仅用于 TTS 朗读 */
    private String english;
    private String phonetic;
    /** spelling 模式题干中文 */
    private String chinese;
    /** spelling 提示：首字母 */
    private String firstLetter;
    /** spelling 提示：单词长度 */
    private Integer wordLength;
    /** choice/listening 的四个选项（乱序） */
    private List<QuizOptionVO> options;
}
