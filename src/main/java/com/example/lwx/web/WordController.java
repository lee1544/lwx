package com.example.lwx.web;

import com.example.lwx.entity.Word;
import com.example.lwx.exception.ApiResponse;
import com.example.lwx.service.WordService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/words")
@RequiredArgsConstructor
public class WordController {

    private final WordService wordService;

    @GetMapping
    public ApiResponse<List<Word>> list(@RequestParam(required = false) Integer grade,
                                        @RequestParam(required = false) Integer semester,
                                        @RequestParam(required = false) Integer unit) {
        return ApiResponse.success(wordService.list(grade, semester, unit));
    }
}
