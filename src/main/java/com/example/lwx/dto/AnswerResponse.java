package com.example.lwx.dto;

import lombok.Data;

@Data
public class AnswerResponse {
    /** 本次获得星星数 */
    private int starsEarned;
    /** 最新总星星数 */
    private int totalStars;
    /** 连续打卡天数 */
    private int streakDays;
    /** 该词是否已被"消灭"出错词本 */
    private boolean wrongResolved;
}
