package com.example.lwx.dto;

import lombok.Data;

@Data
public class WrongWordVO {
    private Long wordId;
    private String english;
    private String chinese;
    private String phonetic;
    private int wrongCount;
    /** 距离"消灭"还差几次连对（未消灭时有效） */
    private int remainToResolve;
    /** 是否已消灭 */
    private boolean resolved;
    /** 消灭时间（已消灭时有效，格式 yyyy-MM-dd） */
    private String resolvedAt;
}
