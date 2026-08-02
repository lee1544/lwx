package com.example.lwx.dto;

import lombok.Data;

@Data
public class MathAnswerResponse {
    /** 本次是否答对（服务端判卷） */
    private boolean correct;
    /** 正确答案（答错时前端提示用） */
    private String answer;
    /** 本次获得星星数 */
    private int starsEarned;
    /** 最新总星星数 */
    private int totalStars;
    /** 连续打卡天数 */
    private int streakDays;
    /** 该题是否已被"消灭"出错题本 */
    private boolean wrongResolved;
}
