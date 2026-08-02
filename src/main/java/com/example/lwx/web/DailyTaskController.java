package com.example.lwx.web;

import com.example.lwx.dto.DailyTaskVO;
import com.example.lwx.exception.ApiResponse;
import com.example.lwx.service.DailyTaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/daily")
@RequiredArgsConstructor
public class DailyTaskController {

    private final DailyTaskService dailyTaskService;

    /** 当前任务组（一组都没有则自动生成第 1 组）；/today 为旧路径兼容 */
    @GetMapping({"/current", "/today"})
    public ApiResponse<DailyTaskVO> current() {
        return ApiResponse.success(dailyTaskService.getCurrent());
    }

    /** 开启下一组（需先完成当前组） */
    @PostMapping("/next")
    public ApiResponse<DailyTaskVO> next() {
        return ApiResponse.success(dailyTaskService.next());
    }

    /** 完成当前组，body: {"wrongWordIds":[1,2]} */
    @PostMapping("/complete")
    public ApiResponse<Map<String, Object>> complete(@RequestBody Map<String, List<Long>> body) {
        return ApiResponse.success(dailyTaskService.complete(body.get("wrongWordIds")));
    }

    /** 最近 30 组成绩单 */
    @GetMapping("/history")
    public ApiResponse<List<DailyTaskVO>> history() {
        return ApiResponse.success(dailyTaskService.history());
    }
}
