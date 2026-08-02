package com.example.lwx.dto;

import lombok.Data;

@Data
public class UnitProgressVO {
    private Integer grade;
    private Integer semester;
    private Integer unit;
    private long totalWords;
    private long masteredWords;
}
