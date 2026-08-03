package com.example.lwx.service;

import com.example.lwx.dto.DailyTaskVO;
import com.example.lwx.entity.DailyTask;
import com.example.lwx.entity.ProgressStatus;
import com.example.lwx.entity.UserProfile;
import com.example.lwx.entity.Word;
import com.example.lwx.entity.WordProgress;
import com.example.lwx.exception.BusinessException;
import com.example.lwx.repository.DailyTaskRepository;
import com.example.lwx.repository.UserProfileRepository;
import com.example.lwx.repository.WordProgressRepository;
import com.example.lwx.repository.WordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DailyTaskService {

    private static final int DAILY_COUNT = 10;
    /** 全对完成奖励星星 / 有错但完成奖励星星 */
    private static final int BONUS_PERFECT = 5;
    private static final int BONUS_NORMAL = 3;
    /** 学习推进的册次顺序：从五上（新版教材）开始，四年级放最后作复习 */
    private static final int[][] BOOK_ORDER = {{5, 1}, {5, 2}, {6, 1}, {6, 2}, {4, 1}, {4, 2}};

    private final DailyTaskRepository dailyTaskRepository;
    private final WordRepository wordRepository;
    private final UserProfileRepository userProfileRepository;
    private final WordProgressRepository wordProgressRepository;
    private final StudyService studyService;
    private final CurrentUserService currentUserService;

    /** 取当前任务组（最新一组），一组都没有则生成第 1 组 */
    @Transactional
    public DailyTaskVO getCurrent() {
        DailyTask task = dailyTaskRepository.findTopByUserIdOrderByIdDesc(currentUserService.currentUserId())
                .orElseGet(() -> createTask(1));
        return toVO(task);
    }

    /** 开启下一组：必须先完成当前组 */
    @Transactional
    public DailyTaskVO next() {
        DailyTask latest = dailyTaskRepository.findTopByUserIdOrderByIdDesc(currentUserService.currentUserId()).orElse(null);
        if (latest != null && !Boolean.TRUE.equals(latest.getCompleted())) {
            throw new BusinessException("先完成当前一组再开下一组哦");
        }
        int nextNo = latest == null ? 1 : (latest.getTaskNo() == null ? 1 : latest.getTaskNo()) + 1;
        return toVO(createTask(nextNo));
    }

    /** 完成当前任务组：记录答错词，发奖励星星 */
    @Transactional
    public Map<String, Object> complete(List<Long> wrongWordIds) {
        DailyTask task = dailyTaskRepository.findTopByUserIdOrderByIdDesc(currentUserService.currentUserId())
                .orElseThrow(() -> new BusinessException("任务不存在，请先领取"));
        if (Boolean.TRUE.equals(task.getCompleted())) {
            throw new BusinessException("这组任务已完成啦");
        }
        // 只保留属于本任务的词 id，防止乱传
        Set<Long> taskIds = new HashSet<>(parseIds(task.getWordIds()));
        List<Long> wrong = wrongWordIds == null ? Collections.emptyList()
                : wrongWordIds.stream().filter(taskIds::contains).distinct().collect(Collectors.toList());
        task.setWrongWordIds(joinIds(wrong));
        task.setCompleted(true);
        task.setCompletedAt(LocalDateTime.now());
        dailyTaskRepository.save(task);

        // 完成一组即视为这 10 个词都过关（错词回队尾重考直到全对才结束），全部标记已掌握，单元进度点亮；
        // 首次答错的词已在小测中进入错词本，仍会另外复习
        for (Long wordId : taskIds) {
            markMastered(wordId);
        }

        int bonus = wrong.isEmpty() ? BONUS_PERFECT : BONUS_NORMAL;
        UserProfile profile = studyService.getOrCreateProfile();
        profile.setTotalStars(profile.getTotalStars() + bonus);
        userProfileRepository.save(profile);

        Map<String, Object> result = new java.util.HashMap<>();
        result.put("bonusStars", bonus);
        result.put("totalStars", profile.getTotalStars());
        return result;
    }

    /** 最近 30 组任务历史（成绩单），新组在前 */
    public List<DailyTaskVO> history() {
        return dailyTaskRepository.findTop30ByUserIdOrderByIdDesc(currentUserService.currentUserId())
                .stream().map(this::toVO).collect(Collectors.toList());
    }

    private void markMastered(Long wordId) {
        WordProgress progress = wordProgressRepository.findByWordIdAndUserId(wordId, currentUserService.currentUserId())
                .orElseGet(() -> {
                    WordProgress p = new WordProgress();
                    p.setWordId(wordId);
                    p.setUserId(currentUserService.currentUserId());
                    return p;
                });
        // 首次掌握时挂上复习排期（3 天后首考）；已掌握的词不重置排期
        if (progress.getStatus() != ProgressStatus.MASTERED) {
            progress.setReviewRound(0);
            progress.setNextReviewDate(LocalDate.now().plusDays(3));
        }
        progress.setStatus(ProgressStatus.MASTERED);
        progress.setLastStudyAt(LocalDateTime.now());
        wordProgressRepository.save(progress);
    }

    private DailyTask createTask(int taskNo) {
        // 已完成任务里出现过的词不再出，未完成任务的词会自然重新入选
        Set<Long> used = dailyTaskRepository.findByUserIdAndCompletedTrue(currentUserService.currentUserId()).stream()
                .flatMap(t -> parseIds(t.getWordIds()).stream())
                .collect(Collectors.toSet());

        List<Word> all = wordRepository.findAll();
        all.sort(Comparator.comparingInt((Word w) -> bookIndex(w.getGrade(), w.getSemester()))
                .thenComparing(Word::getUnit)
                .thenComparing(Word::getId));
        List<Word> picked = all.stream()
                .filter(w -> !used.contains(w.getId()))
                .limit(DAILY_COUNT)
                .collect(Collectors.toList());
        if (picked.isEmpty()) {
            throw new BusinessException("所有单词都学完啦，太厉害了！");
        }

        DailyTask task = new DailyTask();
        task.setUserId(currentUserService.currentUserId());
        task.setTaskNo(taskNo);
        task.setTaskDate(LocalDate.now());
        task.setWordIds(joinIds(picked.stream().map(Word::getId).collect(Collectors.toList())));
        task.setCreatedAt(LocalDateTime.now());
        return dailyTaskRepository.save(task);
    }

    private DailyTaskVO toVO(DailyTask task) {
        List<Long> ids = parseIds(task.getWordIds());
        Set<Long> wrongIds = new HashSet<>(parseIds(task.getWrongWordIds()));
        Map<Long, Word> wordMap = wordRepository.findAllById(ids).stream()
                .collect(Collectors.toMap(Word::getId, Function.identity()));

        DailyTaskVO vo = new DailyTaskVO();
        vo.setId(task.getId());
        vo.setTaskNo(task.getTaskNo() == null ? 1 : task.getTaskNo());
        vo.setTaskDate(task.getTaskDate());
        vo.setCompleted(task.getCompleted());
        // 按任务保存的顺序输出（词库清理后可能缺词，跳过即可）
        List<DailyTaskVO.DailyWordVO> words = new ArrayList<>();
        for (Long id : ids) {
            Word w = wordMap.get(id);
            if (w == null) {
                continue;
            }
            DailyTaskVO.DailyWordVO item = new DailyTaskVO.DailyWordVO();
            item.setWordId(w.getId());
            item.setEnglish(w.getEnglish());
            item.setChinese(w.getChinese());
            item.setPhonetic(w.getPhonetic());
            item.setWrong(wrongIds.contains(w.getId()));
            words.add(item);
        }
        vo.setWords(words);
        return vo;
    }

    private int bookIndex(Integer grade, Integer semester) {
        for (int i = 0; i < BOOK_ORDER.length; i++) {
            if (BOOK_ORDER[i][0] == grade && BOOK_ORDER[i][1] == semester) {
                return i;
            }
        }
        return BOOK_ORDER.length;
    }

    private List<Long> parseIds(String s) {
        if (s == null || s.isEmpty()) {
            return new ArrayList<>();
        }
        return Arrays.stream(s.split(","))
                .map(String::trim).filter(x -> !x.isEmpty())
                .map(Long::valueOf).collect(Collectors.toList());
    }

    private String joinIds(List<Long> ids) {
        return ids.stream().map(String::valueOf).collect(Collectors.joining(","));
    }
}
