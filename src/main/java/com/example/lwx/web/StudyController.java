package com.example.lwx.web;

import com.example.lwx.dto.AnswerRequest;
import com.example.lwx.dto.AnswerResponse;
import com.example.lwx.dto.CardVO;
import com.example.lwx.exception.ApiResponse;
import com.example.lwx.service.StudyService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/study")
@RequiredArgsConstructor
public class StudyController {

    private final StudyService studyService;

    @GetMapping("/cards")
    public ApiResponse<List<CardVO>> cards(@RequestParam Integer grade,
                                           @RequestParam Integer semester,
                                           @RequestParam Integer unit,
                                           @RequestParam(defaultValue = "10") Integer count) {
        return ApiResponse.success(studyService.getCards(grade, semester, unit, count));
    }

    @PostMapping("/answer")
    public ApiResponse<AnswerResponse> answer(@Valid @RequestBody AnswerRequest request) {
        return ApiResponse.success(studyService.answer(request));
    }
}
