package com.example.lwx.dto;

import lombok.Data;

import java.util.List;

/** 家长报告：题型强弱 + 易错题 TOP */
@Data
public class MathReportVO {
    /** 固定 3 条，顺序 DECIMAL, INTEGER, SMART */
    private List<TypeStat> byType;
    /** 按错误次数降序，最多 10 条 */
    private List<TopWrong> topWrong;

    @Data
    public static class TypeStat {
        private String type;
        private String typeName;
        private long total;
        private long correct;
        /** 0-100，total=0 时为 0 */
        private int accuracy;
    }

    @Data
    public static class TopWrong {
        private String problem;
        private String answer;
        private String typeName;
        private int wrongCount;
        private boolean resolved;
    }
}
