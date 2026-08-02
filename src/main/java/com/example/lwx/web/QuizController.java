package com.example.lwx.web;

import com.example.lwx.dto.QuizQuestionVO;
import com.example.lwx.exception.ApiResponse;
import com.example.lwx.service.QuizService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/quiz")
@RequiredArgsConstructor
public class QuizController {

    private final QuizService quizService;

    @GetMapping
    public ApiResponse<List<QuizQuestionVO>> generate(@RequestParam String mode,
                                                      @RequestParam(required = false) String scope,
                                                      @RequestParam(required = false) Integer grade,
                                                      @RequestParam(required = false) Integer semester,
                                                      @RequestParam(required = false) Integer unit,
                                                      @RequestParam(defaultValue = "10") Integer count) {
        return ApiResponse.success(quizService.generate(mode, scope, grade, semester, unit, count));
    }
}
