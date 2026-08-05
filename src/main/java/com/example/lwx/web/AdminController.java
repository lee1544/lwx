package com.example.lwx.web;

import com.example.lwx.dto.AdminStudentVO;
import com.example.lwx.entity.UserProfile;
import com.example.lwx.exception.ApiResponse;
import com.example.lwx.exception.BusinessException;
import com.example.lwx.service.CurrentUserService;
import com.example.lwx.service.DashboardService;
import com.example.lwx.service.MathService;
import com.example.lwx.service.StudyDurationService;
import com.example.lwx.service.StudyService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 系统管理员查看学生数据的只读接口 */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final CurrentUserService currentUserService;
    private final StudyService studyService;
    private final DashboardService dashboardService;
    private final StudyDurationService studyDurationService;
    private final MathService mathService;

    /** 某学生的汇总数据（英语 + 数学 + 学习时长 + 账号总览） */
    @GetMapping("/students/{id}/summary")
    public ApiResponse<AdminStudentVO> summary(@PathVariable Long id) {
        currentUserService.requireAdmin();
        UserProfile profile = studyService.getOrCreateProfile(id);
        if (profile == null) {
            throw new BusinessException("账号不存在");
        }
        AdminStudentVO vo = new AdminStudentVO();
        vo.setId(profile.getId());
        vo.setUsername(profile.getUsername());
        vo.setNickname(profile.getNickname());
        vo.setTotalStars(profile.getTotalStars() == null ? 0 : profile.getTotalStars());
        vo.setMathTotalStars(profile.getMathTotalStars() == null ? 0 : profile.getMathTotalStars());
        vo.setStreakDays(profile.getStreakDays() == null ? 0 : profile.getStreakDays());

        vo.setDashboard(dashboardService.getDashboard(id));
        vo.setDuration(studyDurationService.getDuration(id));
        vo.setAccuracy(dashboardService.getAccuracyDetail(id));
        vo.setCheckin(dashboardService.getCheckinHistory(id));
        vo.setTodayWords(dashboardService.getTodayWords(id));

        vo.setMathStat(mathService.stat(id));
        vo.setMathReport(mathService.report(id));
        vo.setMathAccuracy(mathService.getAccuracyDetail(id));
        vo.setMathCheckin(mathService.getCheckinHistory(id));
        return ApiResponse.success(vo);
    }
}