package com.example.lwx.web;

import com.example.lwx.dto.AccuracyDetailVO;
import com.example.lwx.dto.CheckinHistoryVO;
import com.example.lwx.dto.DashboardVO;
import com.example.lwx.dto.TodayWordsVO;
import com.example.lwx.exception.ApiResponse;
import com.example.lwx.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping
    public ApiResponse<DashboardVO> dashboard() {
        return ApiResponse.success(dashboardService.getDashboard());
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
