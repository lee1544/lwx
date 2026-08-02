package com.example.lwx.dto;

import lombok.Data;

import java.util.List;

/** 连续打卡历史（家长查看） */
@Data
public class CheckinHistoryVO {
    /** 当前连续打卡天数 */
    private int streakDays;
    /** 累计打卡天数 */
    private int totalCheckinDays;
    /** 最近打卡记录，按日期倒序 */
    private List<DayRecord> days;

    @Data
    public static class DayRecord {
        /** yyyy-MM-dd */
        private String date;
        /** 当天做题数 */
        private int answerCount;
    }
}
