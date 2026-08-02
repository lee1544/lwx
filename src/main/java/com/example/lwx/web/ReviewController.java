package com.example.lwx.web;

import com.example.lwx.dto.ReviewVO;
import com.example.lwx.exception.ApiResponse;
import com.example.lwx.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/review")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    /** 今日到期复习词（无到期词时 count=0，首页横幅隐藏） */
    @GetMapping("/today")
    public ApiResponse<ReviewVO> today() {
        return ApiResponse.success(reviewService.today());
    }

    /** 复习作答，body: {"wordId":1,"correct":true} */
    @PostMapping("/answer")
    public ApiResponse<Void> answer(@RequestBody Map<String, Object> body) {
        Long wordId = Long.valueOf(String.valueOf(body.get("wordId")));
        boolean correct = Boolean.TRUE.equals(body.get("correct"));
        reviewService.answer(wordId, correct);
        return ApiResponse.success(null);
    }
}
