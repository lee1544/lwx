package com.example.lwx.dto;

import lombok.Data;

@Data
public class CardVO {
    private Long wordId;
    private String english;
    private String chinese;
    private String phonetic;
    private String status;
}
