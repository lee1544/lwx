package com.example.lwx.service;

import com.example.lwx.dto.AccuracyDetailVO;
import com.example.lwx.dto.CheckinHistoryVO;
import com.example.lwx.dto.DashboardVO;
import com.example.lwx.dto.StudyDurationVO;
import com.example.lwx.dto.TodayWordsVO;
import com.example.lwx.dto.UnitProgressVO;
import com.example.lwx.entity.AnswerRecord;
import com.example.lwx.entity.ProgressStatus;
import com.example.lwx.entity.StudyMode;
import com.example.lwx.entity.UserProfile;
import com.example.lwx.entity.Word;
import com.example.lwx.entity.WordProgress;
import com.example.lwx.entity.WrongBook;
import com.example.lwx.repository.AnswerRecordRepository;
import com.example.lwx.repository.WordProgressRepository;
import com.example.lwx.repository.WordRepository;
import com.example.lwx.repository.WrongBookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");

    private final WordRepository wordRepository;
    private final WordProgressRepository progressRepository;
    private final AnswerRecordRepository answerRecordRepository;
    private final WrongBookRepository wrongBookRepository;
    private final StudyService studyService;
    private final StudyDurationService studyDurationService;
    private final CurrentUserService currentUserService;

    public DashboardVO getDashboard() {
        return getDashboard(currentUserService.currentUserId());
    }

    /** 指定用户的学习总览（管理员查看某学生时用） */
    public DashboardVO getDashboard(Long userId) {
        UserProfile profile = studyService.getOrCreateProfile(userId);
        DashboardVO vo = new DashboardVO();
        vo.setTotalStars(profile.getTotalStars());
        vo.setStreakDays(profile.getStreakDays());
        StudyDurationVO duration = studyDurationService.getDuration(userId);
        vo.setTodayWordSeconds(duration.getTodayWordSeconds());
        vo.setTodayMathSeconds(duration.getTodayMathSeconds());
        vo.setTodayStudySeconds(duration.getTodaySeconds());

        // 今日统计
        LocalDateTime dayStart = LocalDate.now().atStartOfDay();
        List<AnswerRecord> todayRecords = answerRecordRepository
                .findByUserIdAndAnsweredAtBetween(userId, dayStart, dayStart.plusDays(1));
        // 今日已学：只统计今天新学的词（今天之前从未答过的），复习/重考已学过的词不计入
        Set<Long> studiedToday = todayRecords.stream().map(AnswerRecord::getWordId).collect(Collectors.toSet());
        Set<Long> studiedBefore = new HashSet<>(answerRecordRepository
                .findDistinctWordIdByUserIdAndAnsweredAtBefore(userId, dayStart));
        long newToday = studiedToday.stream().filter(id -> !studiedBefore.contains(id)).count();
        vo.setTodayWords(newToday);
        long correct = todayRecords.stream().filter(AnswerRecord::getCorrect).count();
        vo.setTodayAccuracy(todayRecords.isEmpty() ? 0 : (int) (correct * 100 / todayRecords.size()));

        // 单元进度
        Set<Long> masteredIds = progressRepository.findByUserId(userId).stream()
                .filter(p -> p.getStatus() == ProgressStatus.MASTERED)
                .map(WordProgress::getWordId).collect(Collectors.toSet());
        // 全部答题记录按词聚合（wordId -> {答对, 总答}），用于单元正确率
        Map<Long, long[]> accByWord = new HashMap<>();
        for (AnswerRecord r : answerRecordRepository.findByUserIdOrderByAnsweredAtDesc(userId)) {
            long[] a = accByWord.computeIfAbsent(r.getWordId(), k -> new long[2]);
            if (Boolean.TRUE.equals(r.getCorrect())) a[0]++;
            a[1]++;
        }
        Map<String, UnitProgressVO> unitMap = new LinkedHashMap<>();
        List<Word> allWords = wordRepository.findAll();
        allWords.sort(Comparator.comparing(Word::getGrade)
                .thenComparing(Word::getSemester).thenComparing(Word::getUnit));
        for (Word w : allWords) {
            String key = w.getGrade() + "-" + w.getSemester() + "-" + w.getUnit();
            UnitProgressVO up = unitMap.computeIfAbsent(key, k -> {
                UnitProgressVO u = new UnitProgressVO();
                u.setGrade(w.getGrade());
                u.setSemester(w.getSemester());
                u.setUnit(w.getUnit());
                return u;
            });
            up.setTotalWords(up.getTotalWords() + 1);
            if (masteredIds.contains(w.getId())) {
                up.setMasteredWords(up.getMasteredWords() + 1);
            }
            long[] a = accByWord.get(w.getId());
            if (a != null) {
                up.setTotalAnswers(up.getTotalAnswers() + a[1]);
                up.setCorrectAnswers(up.getCorrectAnswers() + a[0]);
            }
        }
        // 计算每个单元正确率（无答题记录保持 -1）
        for (UnitProgressVO up : unitMap.values()) {
            if (up.getTotalAnswers() > 0) {
                up.setAccuracy((int) (up.getCorrectAnswers() * 100 / up.getTotalAnswers()));
            }
        }
        // 只展示已学过的单元（有答题记录或有掌握词），其余单元不出现
        List<UnitProgressVO> studied = unitMap.values().stream()
                .filter(up -> up.getTotalAnswers() > 0 || up.getMasteredWords() > 0)
                .collect(Collectors.toList());
        vo.setUnitProgress(new ArrayList<>(studied));
        return vo;
    }

    /** 正确率详情：今日/累计做题总数 + 错词列表，供家长点开查看 */
    public AccuracyDetailVO getAccuracyDetail() {
        return getAccuracyDetail(currentUserService.currentUserId());
    }

    /** 指定用户正确率详情（管理员查看时用） */
    public AccuracyDetailVO getAccuracyDetail(Long userId) {
        AccuracyDetailVO vo = new AccuracyDetailVO();
        LocalDateTime dayStart = LocalDate.now().atStartOfDay();
        List<AnswerRecord> todayRecords = answerRecordRepository
                .findByUserIdAndAnsweredAtBetween(userId, dayStart, dayStart.plusDays(1));
        long todayCorrect = todayRecords.stream().filter(AnswerRecord::getCorrect).count();
        vo.setTodayTotal(todayRecords.size());
        vo.setTodayCorrect((int) todayCorrect);
        vo.setTodayWrong(todayRecords.size() - (int) todayCorrect);
        vo.setTodayAccuracy(todayRecords.isEmpty() ? 0 : (int) (todayCorrect * 100 / todayRecords.size()));

        long total = answerRecordRepository.countByUserId(userId);
        long totalCorrect = answerRecordRepository.countByUserIdAndCorrectTrue(userId);
        vo.setTotalTotal((int) total);
        vo.setTotalCorrect((int) totalCorrect);
        vo.setTotalWrong((int) (total - totalCorrect));
        vo.setTotalAccuracy(total == 0 ? 0 : (int) (totalCorrect * 100 / total));

        Map<Long, Word> wordMap = wordRepository.findAll().stream()
                .collect(Collectors.toMap(Word::getId, Function.identity()));
        vo.setTodayWrongs(groupWrongs(todayRecords, wordMap));
        vo.setBookWrongs(bookWrongs(wordMap, userId));
        return vo;
    }

    /** 连续打卡历史（英语模块）：按英语答题记录按天聚合，供家长查看 */
    public CheckinHistoryVO getCheckinHistory() {
        return getCheckinHistory(currentUserService.currentUserId());
    }

    /** 指定用户英语打卡历史（管理员查看时用） */
    public CheckinHistoryVO getCheckinHistory(Long userId) {
        UserProfile profile = studyService.getOrCreateProfile(userId);
        CheckinHistoryVO vo = new CheckinHistoryVO();
        vo.setStreakDays(profile.getStreakDays() == null ? 0 : profile.getStreakDays());

        Map<LocalDate, Long> counts = answerRecordRepository
                .findAnsweredTimesByUserId(userId).stream()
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

    /** 今日学习单词表：今日新学（首次作答） + 以前学过今天复习，两个 tab */
    public TodayWordsVO getTodayWords() {
        return getTodayWords(currentUserService.currentUserId());
    }

    /** 指定用户今日学习单词表（管理员查看时用） */
    public TodayWordsVO getTodayWords(Long userId) {
        TodayWordsVO vo = new TodayWordsVO();
        LocalDateTime dayStart = LocalDate.now().atStartOfDay();
        List<AnswerRecord> todayRecords = answerRecordRepository
                .findByUserIdAndAnsweredAtBetween(userId, dayStart, dayStart.plusDays(1));
        Set<Long> studiedBefore = new HashSet<>(answerRecordRepository
                .findDistinctWordIdByUserIdAndAnsweredAtBefore(userId, dayStart));

        Map<Long, Word> wordMap = wordRepository.findAll().stream()
                .collect(Collectors.toMap(Word::getId, Function.identity()));
        Map<Long, ProgressStatus> statusMap = progressRepository.findByUserId(userId).stream()
                .collect(Collectors.toMap(WordProgress::getWordId, WordProgress::getStatus, (a, b) -> a));

        vo.setWords(buildTodayItems(todayRecords, r -> !studiedBefore.contains(r.getWordId()), wordMap, statusMap));
        vo.setOldWords(buildTodayItems(todayRecords, r -> studiedBefore.contains(r.getWordId()), wordMap, statusMap));
        vo.setNewWordCount(vo.getWords().size());
        vo.setOldWordCount(vo.getOldWords().size());
        return vo;
    }

    /** 把今日答题记录按条件分组，汇总成单词列表（按最近作答时间倒序） */
    private List<TodayWordsVO.WordItem> buildTodayItems(List<AnswerRecord> todayRecords,
            java.util.function.Predicate<AnswerRecord> filter, Map<Long, Word> wordMap,
            Map<Long, ProgressStatus> statusMap) {
        Map<Long, List<AnswerRecord>> byWord = todayRecords.stream()
                .filter(filter)
                .collect(Collectors.groupingBy(AnswerRecord::getWordId, LinkedHashMap::new, Collectors.toList()));
        List<TodayWordsVO.WordItem> items = new ArrayList<>();
        for (Map.Entry<Long, List<AnswerRecord>> e : byWord.entrySet()) {
            Word w = wordMap.get(e.getKey());
            if (w == null) {
                continue;
            }
            List<AnswerRecord> list = e.getValue();
            long correct = list.stream().filter(AnswerRecord::getCorrect).count();
            TodayWordsVO.WordItem item = new TodayWordsVO.WordItem();
            item.setWordId(w.getId());
            item.setEnglish(w.getEnglish());
            item.setChinese(w.getChinese());
            item.setPhonetic(w.getPhonetic());
            item.setModeNames(list.stream().map(r -> modeName(r.getMode())).distinct().collect(Collectors.joining("/")));
            item.setCorrectCount((int) correct);
            item.setWrongCount(list.size() - (int) correct);
            item.setMastered(statusMap.get(w.getId()) == ProgressStatus.MASTERED);
            items.add(item);
        }
        items.sort(Comparator.comparing((TodayWordsVO.WordItem it) -> byWord.get(it.getWordId()).stream()
                        .map(AnswerRecord::getAnsweredAt).filter(Objects::nonNull)
                        .max(Comparator.naturalOrder()).orElse(LocalDateTime.MIN))
                .reversed());
        return items;
    }

    /** 今日答错词去重汇总：词 + 题型 + 次数 + 最近时间 */
    private List<AccuracyDetailVO.WrongItem> groupWrongs(List<AnswerRecord> records, Map<Long, Word> wordMap) {
        Map<Long, List<AnswerRecord>> byWord = records.stream()
                .filter(r -> !r.getCorrect())
                .collect(Collectors.groupingBy(AnswerRecord::getWordId, LinkedHashMap::new, Collectors.toList()));
        List<AccuracyDetailVO.WrongItem> items = new ArrayList<>();
        for (List<AnswerRecord> list : byWord.values()) {
            AnswerRecord latest = list.stream().max(Comparator.comparing(AnswerRecord::getAnsweredAt)).orElse(null);
            Word w = wordMap.get(latest.getWordId());
            if (w == null || latest == null) {
                continue;
            }
            AccuracyDetailVO.WrongItem item = new AccuracyDetailVO.WrongItem();
            item.setWordId(w.getId());
            item.setEnglish(w.getEnglish());
            item.setChinese(w.getChinese());
            item.setPhonetic(w.getPhonetic());
            item.setModeNames(list.stream().map(r -> modeName(r.getMode())).distinct().collect(Collectors.joining("/")));
            item.setWrongCount(list.size());
            item.setWrongAt(latest.getAnsweredAt() == null ? "" : latest.getAnsweredAt().format(TIME_FMT));
            items.add(item);
        }
        items.sort(Comparator.comparing(AccuracyDetailVO.WrongItem::getWrongAt).reversed());
        return items;
    }

    /** 错词本未消灭的词 */
    private List<AccuracyDetailVO.WrongItem> bookWrongs(Map<Long, Word> wordMap, Long userId) {
        List<AccuracyDetailVO.WrongItem> items = new ArrayList<>();
        for (WrongBook wb : wrongBookRepository.findByUserIdAndResolvedFalse(userId)) {
            Word w = wordMap.get(wb.getWordId());
            if (w == null) {
                continue;
            }
            AccuracyDetailVO.WrongItem item = new AccuracyDetailVO.WrongItem();
            item.setWordId(w.getId());
            item.setEnglish(w.getEnglish());
            item.setChinese(w.getChinese());
            item.setPhonetic(w.getPhonetic());
            item.setWrongCount(wb.getWrongCount() == null ? 0 : wb.getWrongCount());
            items.add(item);
        }
        return items;
    }

    private String modeName(StudyMode mode) {
        if (mode == null) {
            return "";
        }
        switch (mode) {
            case CARD: return "图记";
            case SPELLING: return "拼写";
            case LISTENING: return "听音";
            default: return "选择题";
        }
    }
}
