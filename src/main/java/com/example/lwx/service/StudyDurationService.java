package com.example.lwx.service;

import com.example.lwx.dto.StudyDurationVO;
import com.example.lwx.entity.StudyDuration;
import com.example.lwx.repository.StudyDurationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class StudyDurationService {

    private final StudyDurationRepository repository;
    private final CurrentUserService currentUserService;

    /** 累加今天的学习时长（秒），按分类 word/math */
    @Transactional
    public void addSeconds(int seconds, String category) {
        if (seconds <= 0) {
            return;
        }
        String cat = StudyDuration.CATEGORY_MATH.equals(category) ? StudyDuration.CATEGORY_MATH : StudyDuration.CATEGORY_WORD;
        final String finalCat = cat;
        Long userId = currentUserService.currentUserId();
        LocalDate today = LocalDate.now();
        StudyDuration d = repository
                .findByUserIdAndStudyDateAndCategory(userId, today, finalCat).orElseGet(() -> {
                    StudyDuration nd = new StudyDuration();
                    nd.setUserId(userId);
                    nd.setStudyDate(today);
                    nd.setCategory(finalCat);
                    nd.setDurationSeconds(0);
                    return repository.save(nd);
                });
        d.setDurationSeconds(d.getDurationSeconds() + seconds);
        repository.save(d);
    }

    /** 今日时长（总/背单词/数学）+ 最近 7 天 */
    @Transactional(readOnly = true)
    public StudyDurationVO getDuration() {
        return getDuration(currentUserService.currentUserId());
    }

    /** 指定用户今日时长 + 最近 7 天（管理员查看某学生时用） */
    @Transactional(readOnly = true)
    public StudyDurationVO getDuration(Long userId) {
        Long uid = userId;
        LocalDate today = LocalDate.now();
        LocalDate start = today.minusDays(6);
        List<StudyDuration> rows = repository.findByUserIdAndStudyDateBetween(uid, start, today);

        Map<LocalDate, int[]> byDate = new HashMap<>(); // date -> [word, math]
        for (StudyDuration d : rows) {
            int[] a = byDate.computeIfAbsent(d.getStudyDate(), k -> new int[2]);
            if (StudyDuration.CATEGORY_MATH.equals(d.getCategory())) {
                a[1] += d.getDurationSeconds();
            } else {
                a[0] += d.getDurationSeconds();
            }
        }

        StudyDurationVO vo = new StudyDurationVO();
        int[] todayArr = byDate.getOrDefault(today, new int[2]);
        vo.setTodayWordSeconds(todayArr[0]);
        vo.setTodayMathSeconds(todayArr[1]);
        vo.setTodaySeconds(todayArr[0] + todayArr[1]);
        List<StudyDurationVO.DayStat> days = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            LocalDate d = today.minusDays(i);
            int[] a = byDate.getOrDefault(d, new int[2]);
            StudyDurationVO.DayStat s = new StudyDurationVO.DayStat();
            s.setDate(d.toString());
            s.setWordSeconds(a[0]);
            s.setMathSeconds(a[1]);
            s.setSeconds(a[0] + a[1]);
            days.add(s);
        }
        vo.setWeekDays(days);
        return vo;
    }
}
