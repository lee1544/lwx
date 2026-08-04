package com.example.lwx.web;

import com.example.lwx.dto.AccuracyDetailVO;
import com.example.lwx.dto.CheckinHistoryVO;
import com.example.lwx.dto.DashboardVO;
import com.example.lwx.dto.StudyDurationRequest;
import com.example.lwx.dto.StudyDurationVO;
import com.example.lwx.dto.TodayWordsVO;
import com.example.lwx.exception.ApiResponse;
import com.example.lwx.service.DashboardService;
import com.example.lwx.service.StudyDurationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;
    private final StudyDurationService studyDurationService;

    @GetMapping
    public ApiResponse<DashboardVO> dashboard() {
        return ApiResponse.success(dashboardService.getDashboard());
    }

    /** 上报学习时长（前端定时累计活跃秒数，分类 word/math） */
    @PostMapping("/study-duration")
    public ApiResponse<Void> addStudyDuration(@RequestBody StudyDurationRequest request) {
        studyDurationService.addSeconds(request.getSeconds(), request.getCategory());
        return ApiResponse.success(null);
    }

    /** 学习时长统计：今日 + 最近 7 天 */
    @GetMapping("/study-duration")
    public ApiResponse<StudyDurationVO> studyDuration() {
        return ApiResponse.success(studyDurationService.getDuration());
    }

    /** 正确率详情（做题总数 + 错词列表） */
    @GetMapping("/accuracy-detail")
    public ApiResponse<AccuracyDetailVO> accuracyDetail() {
        return ApiResponse.success(dashboardService.getAccuracyDetail());
    }

    /** 连续打卡历史 */
    @GetMapping("/checkin-history")
    public ApiResponse<CheckinHistoryVO> checkinHistory() {
        return ApiResponse.success(dashboardService.getCheckinHistory());
    }

    /** 今日新学单词表 */
    @GetMapping("/today-words")
    public ApiResponse<TodayWordsVO> todayWords() {
        return ApiResponse.success(dashboardService.getTodayWords());
    }
}
