package com.example.lwx.web;

import com.example.lwx.dto.MathAccuracyDetailVO;
import com.example.lwx.dto.MathAnswerRequest;
import com.example.lwx.dto.MathAnswerResponse;
import com.example.lwx.dto.MathChallengeVO;
import com.example.lwx.dto.MathProblemVO;
import com.example.lwx.dto.MathReportVO;
import com.example.lwx.dto.MathStatVO;
import com.example.lwx.dto.MathTodayVO;
import com.example.lwx.dto.MathWrongVO;
import com.example.lwx.dto.CheckinHistoryVO;
import com.example.lwx.entity.MathProblemType;
import com.example.lwx.exception.ApiResponse;
import com.example.lwx.service.MathChallengeService;
import com.example.lwx.service.MathService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/math")
@RequiredArgsConstructor
public class MathController {

    private final MathService mathService;
    private final MathChallengeService challengeService;

    @GetMapping("/problems")
    public ApiResponse<List<MathProblemVO>> problems(@RequestParam MathProblemType type,
                                                     @RequestParam(defaultValue = "1") Integer level,
                                                     @RequestParam(defaultValue = "10") Integer count) {
        return ApiResponse.success(mathService.generate(type, level, count));
    }

    @GetMapping("/wrong-problems")
    public ApiResponse<List<MathProblemVO>> wrongProblems() {
        return ApiResponse.success(mathService.wrongProblems());
    }

    @PostMapping("/answer")
    public ApiResponse<MathAnswerResponse> answer(@Valid @RequestBody MathAnswerRequest request) {
        return ApiResponse.success(mathService.answer(request));
    }

    @GetMapping("/stat")
    public ApiResponse<MathStatVO> stat() {
        return ApiResponse.success(mathService.stat());
    }

    /** 今日做题记录 */
    @GetMapping("/today-logs")
    public ApiResponse<MathTodayVO> todayLogs() {
        return ApiResponse.success(mathService.getTodayLogs());
    }

    /** 数学连续打卡历史（与英语独立计算） */
    @GetMapping("/checkin-history")
    public ApiResponse<CheckinHistoryVO> checkinHistory() {
        return ApiResponse.success(mathService.getCheckinHistory());
    }

    /** 正确率详情（做题总数 + 错题列表） */
    @GetMapping("/accuracy-detail")
    public ApiResponse<MathAccuracyDetailVO> accuracyDetail() {
        return ApiResponse.success(mathService.getAccuracyDetail());
    }

    @GetMapping("/wrongbook")
    public ApiResponse<List<MathWrongVO>> wrongbook() {
        return ApiResponse.success(mathService.wrongBook());
    }

    /** 已消灭的历史错题 */
    @GetMapping("/wrongbook/resolved")
    public ApiResponse<List<MathWrongVO>> wrongbookResolved() {
        return ApiResponse.success(mathService.wrongBookResolved());
    }

    /** 家长报告：题型强弱 + 易错题 TOP */
    @GetMapping("/report")
    public ApiResponse<MathReportVO> report() {
        return ApiResponse.success(mathService.report());
    }

    /* ---------- 口算闯关 ---------- */

    /** 当前闯关组（无则自动生成第 1 组） */
    @GetMapping("/challenge/current")
    public ApiResponse<MathChallengeVO> challengeCurrent() {
        return ApiResponse.success(challengeService.getCurrent());
    }

    /** 开启下一关（需先完成当前关） */
    @PostMapping("/challenge/next")
    public ApiResponse<MathChallengeVO> challengeNext() {
        return ApiResponse.success(challengeService.next());
    }

    /** 完成当前关，body: {"wrongIndexes":[0,3]} */
    @PostMapping("/challenge/complete")
    public ApiResponse<Map<String, Object>> challengeComplete(@RequestBody Map<String, List<Integer>> body) {
        return ApiResponse.success(challengeService.complete(body.get("wrongIndexes")));
    }

    /** 最近 30 关成绩单 */
    @GetMapping("/challenge/history")
    public ApiResponse<List<MathChallengeVO>> challengeHistory() {
        return ApiResponse.success(challengeService.history());
    }
}
