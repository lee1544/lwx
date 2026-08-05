package com.example.lwx.service;

import com.example.lwx.dto.MathAccuracyDetailVO;
import com.example.lwx.dto.MathAnswerRequest;
import com.example.lwx.dto.MathAnswerResponse;
import com.example.lwx.dto.MathProblemVO;
import com.example.lwx.dto.MathReportVO;
import com.example.lwx.dto.MathStatVO;
import com.example.lwx.dto.MathTodayVO;
import com.example.lwx.dto.MathWrongVO;
import com.example.lwx.dto.CheckinHistoryVO;
import com.example.lwx.entity.MathAnswerLog;
import com.example.lwx.entity.MathProblemType;
import com.example.lwx.entity.MathWrongProblem;
import com.example.lwx.entity.UserProfile;
import com.example.lwx.repository.MathAnswerLogRepository;
import com.example.lwx.repository.MathWrongProblemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MathService {

    private static final int WRONG_RESOLVE_STREAK = 3;
    private static final int MAX_COUNT = 30;
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final MathProblemGenerator generator;
    private final MathAnswerLogRepository answerLogRepository;
    private final MathWrongProblemRepository wrongRepository;
    private final StudyService studyService;
    private final CurrentUserService currentUserService;

    /** 生成一批题目 */
    public List<MathProblemVO> generate(MathProblemType type, int level, int count) {
        int lv = Math.min(3, Math.max(0, level));
        int n = Math.min(MAX_COUNT, Math.max(1, count));
        List<MathProblemVO> list = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            list.add(generator.generate(type, lv));
        }
        return list;
    }

    /** 从错题本取题重练 */
    public List<MathProblemVO> wrongProblems() {
        List<MathWrongProblem> wrongs = wrongRepository.findByUserIdAndResolvedFalse(currentUserService.currentUserId());
        List<MathProblemVO> list = new ArrayList<>(wrongs.size());
        for (MathWrongProblem w : wrongs) {
            MathProblemVO vo = new MathProblemVO();
            vo.setProblem(w.getProblem());
            vo.setAnswer(w.getAnswer());
            vo.setType(w.getType().name());
            vo.setLevel(w.getLevel() == null ? 1 : w.getLevel());
            list.add(vo);
        }
        return list;
    }

    @Transactional
    public MathAnswerResponse answer(MathAnswerRequest request) {
        LocalDateTime now = LocalDateTime.now();
        boolean correct = numericEquals(request.getUserAnswer(), request.getAnswer());

        // 1. 答题流水
        MathAnswerLog log = new MathAnswerLog();
        log.setUserId(currentUserService.currentUserId());
        log.setProblem(request.getProblem());
        log.setAnswer(request.getAnswer());
        log.setUserAnswer(request.getUserAnswer());
        log.setType(request.getType());
        log.setLevel(request.getLevel());
        log.setCorrect(correct);
        log.setAnsweredAt(now);
        answerLogRepository.save(log);

        // 2. 错题本进出
        boolean wrongResolved = false;
        if (!correct) {
            MathWrongProblem wrong = wrongRepository
                    .findByProblemAndUserId(request.getProblem(), currentUserService.currentUserId())
                    .orElseGet(() -> {
                        MathWrongProblem w = new MathWrongProblem();
                        w.setUserId(currentUserService.currentUserId());
                        w.setProblem(request.getProblem());
                        return w;
                    });
            wrong.setAnswer(request.getAnswer());
            wrong.setType(request.getType());
            wrong.setLevel(request.getLevel());
            wrong.setWrongCount(wrong.getWrongCount() + 1);
            wrong.setStreakCorrect(0);
            wrong.setResolved(false);
            wrong.setResolvedAt(null);
            wrong.setLastWrongAt(now);
            wrongRepository.save(wrong);
        } else {
            MathWrongProblem wrong = wrongRepository
                    .findByProblemAndUserId(request.getProblem(), currentUserService.currentUserId())
                    .orElse(null);
            if (wrong != null && !wrong.getResolved()) {
                wrong.setStreakCorrect(wrong.getStreakCorrect() + 1);
                if (wrong.getStreakCorrect() >= WRONG_RESOLVE_STREAK) {
                    wrong.setResolved(true);
                    wrong.setResolvedAt(now);
                    wrongResolved = true;
                }
                wrongRepository.save(wrong);
            }
        }

        // 3. 星星（答对得 1 星，与英语选择题一致）；打卡天数由 math_answer_log 单独计算，与英语互不影响
        UserProfile profile = studyService.getOrCreateProfile();
        int stars = correct ? 1 : 0;
        profile.setMathTotalStars(profile.getMathTotalStars() + stars);
        studyService.saveProfile(profile);

        MathAnswerResponse response = new MathAnswerResponse();
        response.setCorrect(correct);
        response.setAnswer(request.getAnswer());
        response.setStarsEarned(stars);
        response.setTotalStars(profile.getMathTotalStars());
        response.setStreakDays(calcStreak(currentUserService.currentUserId()));
        response.setWrongResolved(wrongResolved);
        return response;
    }

    public MathStatVO stat() {
        return stat(currentUserService.currentUserId());
    }

    /** 指定用户数学统计（管理员查看某学生时用） */
    public MathStatVO stat(Long userId) {
        UserProfile profile = studyService.getOrCreateProfile(userId);
        MathStatVO vo = new MathStatVO();
        vo.setTotalStars(profile.getMathTotalStars());
        vo.setStreakDays(calcStreak(userId));

        LocalDateTime dayStart = LocalDate.now().atStartOfDay();
        List<MathAnswerLog> today = answerLogRepository
                .findByUserIdAndAnsweredAtBetween(userId, dayStart, dayStart.plusDays(1));
        vo.setTodayCount(today.size());
        long todayCorrect = today.stream().filter(MathAnswerLog::getCorrect).count();
        vo.setTodayAccuracy(today.isEmpty() ? 0 : (int) (todayCorrect * 100 / today.size()));

        long total = answerLogRepository.countByUserId(userId);
        long totalCorrect = answerLogRepository.countByUserIdAndCorrectTrue(userId);
        vo.setTotalAccuracy(total == 0 ? 0 : (int) (totalCorrect * 100 / total));

        vo.setWrongCount(wrongRepository.findByUserIdAndResolvedFalse(userId).size());
        return vo;
    }

    /** 数学连续打卡天数：按数学答题记录从最近活动日往前数连续天数，与英语独立计算 */
    private int calcStreak(Long userId) {
        Set<LocalDate> days = answerLogRepository.findAnsweredTimesByUserId(userId).stream()
                .filter(Objects::nonNull)
                .map(LocalDateTime::toLocalDate)
                .collect(Collectors.toSet());
        LocalDate today = LocalDate.now();
        LocalDate cursor = days.contains(today) ? today
                : days.stream().max(Comparator.naturalOrder()).orElse(null);
        if (cursor == null) {
            return 0;
        }
        int streak = 0;
        while (days.contains(cursor)) {
            streak++;
            cursor = cursor.minusDays(1);
        }
        return streak;
    }

    /** 数学打卡历史：按数学答题记录按天聚合，供家长查看 */
    public CheckinHistoryVO getCheckinHistory() {
        return getCheckinHistory(currentUserService.currentUserId());
    }

    /** 指定用户数学打卡历史（管理员查看时用） */
    public CheckinHistoryVO getCheckinHistory(Long userId) {
        CheckinHistoryVO vo = new CheckinHistoryVO();
        vo.setStreakDays(calcStreak(userId));

        Map<LocalDate, Long> counts = answerLogRepository.findAnsweredTimesByUserId(userId).stream()
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(LocalDateTime::toLocalDate, LinkedHashMap::new, Collectors.counting()));
        vo.setTotalCheckinDays(counts.size());

        List<CheckinHistoryVO.DayRecord> days = counts.entrySet().stream()
                .sorted(Map.Entry.<LocalDate, Long>comparingByKey().reversed())
                .limit(60)
                .map(e -> {
                    CheckinHistoryVO.DayRecord d = new CheckinHistoryVO.DayRecord();
                    d.setDate(e.getKey().toString());
                    d.setAnswerCount(e.getValue().intValue());
                    return d;
                })
                .collect(Collectors.toList());
        vo.setDays(days);
        return vo;
    }

    /** 今日做题记录：每道题的作答情况，按时间倒序 */
    public MathTodayVO getTodayLogs() {
        return getTodayLogs(currentUserService.currentUserId());
    }

    /** 指定用户今日做题记录（管理员查看时用） */
    public MathTodayVO getTodayLogs(Long userId) {
        MathTodayVO vo = new MathTodayVO();
        LocalDateTime dayStart = LocalDate.now().atStartOfDay();
        List<MathAnswerLog> today = answerLogRepository
                .findByUserIdAndAnsweredAtBetween(userId, dayStart, dayStart.plusDays(1));
        vo.setTodayTotal(today.size());

        List<MathTodayVO.ProblemItem> problems = today.stream()
                .sorted(Comparator.comparing(MathAnswerLog::getAnsweredAt).reversed())
                .map(l -> {
                    MathTodayVO.ProblemItem item = new MathTodayVO.ProblemItem();
                    item.setProblem(l.getProblem());
                    item.setAnswer(l.getAnswer());
                    item.setUserAnswer(l.getUserAnswer());
                    item.setTypeName(typeName(l.getType()));
                    item.setLevel(l.getLevel() == null ? 1 : l.getLevel());
                    item.setCorrect(Boolean.TRUE.equals(l.getCorrect()));
                    item.setTime(l.getAnsweredAt() == null ? "" : l.getAnsweredAt().format(TIME_FMT));
                    return item;
                })
                .collect(Collectors.toList());
        vo.setProblems(problems);
        return vo;
    }

    public List<MathWrongVO> wrongBook() {
        return wrongBook(currentUserService.currentUserId());
    }

    /** 指定用户未消灭错题（管理员查看时用） */
    public List<MathWrongVO> wrongBook(Long userId) {
        return toWrongVO(wrongRepository.findByUserIdAndResolvedFalse(userId));
    }

    /** 已消灭的历史错题，按消灭时间倒序 */
    public List<MathWrongVO> wrongBookResolved() {
        return wrongBookResolved(currentUserService.currentUserId());
    }

    /** 指定用户已消灭错题（管理员查看时用） */
    public List<MathWrongVO> wrongBookResolved(Long userId) {
        List<MathWrongVO> list = toWrongVO(wrongRepository.findByUserIdAndResolvedTrue(userId));
        list.sort((a, b) -> String.valueOf(b.getResolvedAt()).compareTo(String.valueOf(a.getResolvedAt())));
        return list;
    }

    private List<MathWrongVO> toWrongVO(List<MathWrongProblem> wrongs) {
        List<MathWrongVO> list = new ArrayList<>(wrongs.size());
        for (MathWrongProblem w : wrongs) {
            MathWrongVO vo = new MathWrongVO();
            vo.setProblem(w.getProblem());
            vo.setAnswer(w.getAnswer());
            vo.setWrongCount(w.getWrongCount());
            vo.setRemainToResolve(Math.max(0, WRONG_RESOLVE_STREAK - w.getStreakCorrect()));
            vo.setResolved(Boolean.TRUE.equals(w.getResolved()));
            if (w.getResolvedAt() != null) {
                vo.setResolvedAt(w.getResolvedAt().format(DATE_FMT));
            }
            list.add(vo);
        }
        return list;
    }

    /** 正确率详情：今日/累计做题总数 + 错题列表，供家长点开查看 */
    public MathAccuracyDetailVO getAccuracyDetail() {
        return getAccuracyDetail(currentUserService.currentUserId());
    }

    /** 指定用户正确率详情（管理员查看时用） */
    public MathAccuracyDetailVO getAccuracyDetail(Long userId) {
        MathAccuracyDetailVO vo = new MathAccuracyDetailVO();
        LocalDateTime dayStart = LocalDate.now().atStartOfDay();
        List<MathAnswerLog> todayLogs = answerLogRepository
                .findByUserIdAndAnsweredAtBetween(userId, dayStart, dayStart.plusDays(1));
        long todayCorrect = todayLogs.stream().filter(MathAnswerLog::getCorrect).count();
        vo.setTodayTotal(todayLogs.size());
        vo.setTodayCorrect((int) todayCorrect);
        vo.setTodayWrong(todayLogs.size() - (int) todayCorrect);
        vo.setTodayAccuracy(todayLogs.isEmpty() ? 0 : (int) (todayCorrect * 100 / todayLogs.size()));

        long total = answerLogRepository.countByUserId(userId);
        long totalCorrect = answerLogRepository.countByUserIdAndCorrectTrue(userId);
        vo.setTotalTotal((int) total);
        vo.setTotalCorrect((int) totalCorrect);
        vo.setTotalWrong((int) (total - totalCorrect));
        vo.setTotalAccuracy(total == 0 ? 0 : (int) (totalCorrect * 100 / total));

        vo.setTodayWrongs(groupWrongs(todayLogs));
        vo.setBookWrongs(bookWrongs(userId));
        return vo;
    }

    /** 今日答错题去重汇总：题面 + 孩子作答 + 正确答案 + 次数 + 最近时间 */
    private List<MathAccuracyDetailVO.WrongItem> groupWrongs(List<MathAnswerLog> logs) {
        Map<String, List<MathAnswerLog>> byProblem = logs.stream()
                .filter(l -> !l.getCorrect())
                .collect(Collectors.groupingBy(MathAnswerLog::getProblem, LinkedHashMap::new, Collectors.toList()));
        List<MathAccuracyDetailVO.WrongItem> items = new ArrayList<>();
        for (List<MathAnswerLog> list : byProblem.values()) {
            MathAnswerLog latest = list.stream().max(Comparator.comparing(MathAnswerLog::getAnsweredAt)).orElse(null);
            if (latest == null) {
                continue;
            }
            MathAccuracyDetailVO.WrongItem item = new MathAccuracyDetailVO.WrongItem();
            item.setProblem(latest.getProblem());
            item.setAnswer(latest.getAnswer());
            item.setUserAnswer(latest.getUserAnswer());
            item.setTypeName(typeName(latest.getType()));
            item.setLevel(latest.getLevel() == null ? 1 : latest.getLevel());
            item.setWrongCount(list.size());
            item.setWrongAt(latest.getAnsweredAt() == null ? "" : latest.getAnsweredAt().format(TIME_FMT));
            items.add(item);
        }
        items.sort(Comparator.comparing(MathAccuracyDetailVO.WrongItem::getWrongAt).reversed());
        return items;
    }

    /** 错题本未消灭的题 */
    private List<MathAccuracyDetailVO.WrongItem> bookWrongs(Long userId) {
        List<MathAccuracyDetailVO.WrongItem> items = new ArrayList<>();
        for (MathWrongProblem w : wrongRepository.findByUserIdAndResolvedFalse(userId)) {
            MathAccuracyDetailVO.WrongItem item = new MathAccuracyDetailVO.WrongItem();
            item.setProblem(w.getProblem());
            item.setAnswer(w.getAnswer());
            item.setTypeName(typeName(w.getType()));
            item.setLevel(w.getLevel() == null ? 1 : w.getLevel());
            item.setWrongCount(w.getWrongCount() == null ? 0 : w.getWrongCount());
            items.add(item);
        }
        return items;
    }

    /** 家长报告：三题型累计正确率 + 易错题 TOP10 */
    public MathReportVO report() {
        return report(currentUserService.currentUserId());
    }

    /** 指定用户家长报告（管理员查看时用） */
    public MathReportVO report(Long userId) {
        MathReportVO vo = new MathReportVO();

        List<MathReportVO.TypeStat> byType = new ArrayList<>();
        for (MathProblemType type : MathProblemType.values()) {
            MathReportVO.TypeStat stat = new MathReportVO.TypeStat();
            stat.setType(type.name());
            stat.setTypeName(typeName(type));
            long total = answerLogRepository.countByUserIdAndType(userId, type);
            long correct = answerLogRepository.countByUserIdAndTypeAndCorrectTrue(userId, type);
            stat.setTotal(total);
            stat.setCorrect(correct);
            stat.setAccuracy(total == 0 ? 0 : (int) (correct * 100 / total));
            byType.add(stat);
        }
        vo.setByType(byType);

        List<MathReportVO.TopWrong> topWrong = new ArrayList<>();
        for (MathWrongProblem w : wrongRepository.findTop10ByUserIdOrderByWrongCountDesc(userId)) {
            MathReportVO.TopWrong item = new MathReportVO.TopWrong();
            item.setProblem(w.getProblem());
            item.setAnswer(w.getAnswer());
            item.setTypeName(typeName(w.getType()));
            item.setWrongCount(w.getWrongCount() == null ? 0 : w.getWrongCount());
            item.setResolved(Boolean.TRUE.equals(w.getResolved()));
            topWrong.add(item);
        }
        vo.setTopWrong(topWrong);
        return vo;
    }

    private String typeName(MathProblemType type) {
        switch (type) {
            case DECIMAL: return "小数乘除";
            case INTEGER: return "整数四则";
            default: return "凑整巧算";
        }
    }

    /** 数值比对：0.5、.5、0.50 均视为相等；无法解析视为答错 */
    private boolean numericEquals(String userAnswer, String correct) {
        if (userAnswer == null) {
            return false;
        }
        String u = userAnswer.trim();
        if (u.isEmpty()) {
            return false;
        }
        try {
            return new BigDecimal(u).compareTo(new BigDecimal(correct.trim())) == 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
