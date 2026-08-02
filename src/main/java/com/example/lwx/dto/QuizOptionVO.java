package com.example.lwx.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class QuizOptionVO {
    private Long wordId;
    private String english;
    private String chinese;
}
