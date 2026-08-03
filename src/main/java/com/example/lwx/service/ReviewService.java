package com.example.lwx.service;

import com.example.lwx.dto.ReviewVO;
import com.example.lwx.entity.ProgressStatus;
import com.example.lwx.entity.Word;
import com.example.lwx.entity.WordProgress;
import com.example.lwx.exception.BusinessException;
import com.example.lwx.repository.WordProgressRepository;
import com.example.lwx.repository.WordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReviewService {

    /** 每日复习上限，存量词到期扎堆时自然分批 */
    private static final int DAILY_LIMIT = 15;
    /** 间隔序列：掌握后第 3 天首考，之后 7/15/30 天 */
    private static final int[] INTERVAL_DAYS = {3, 7, 15, 30};
    private static final int MAX_ROUND = 4;

    private final WordProgressRepository progressRepository;
    private final WordRepository wordRepository;
    private final CurrentUserService currentUserService;

    /** 今日到期复习词（≤15 个），顺带给存量已掌握词补排期 */
    @Transactional
    public ReviewVO today() {
        LocalDate today = LocalDate.now();
        // 存量 MASTERED 词（历史无排期字段，review_round=null）首次补上"3 天后到期"；
        // 已毕业词 review_round=4 且 next=null，保持不动
        List<WordProgress> unscheduled = progressRepository
                .findByUserIdAndStatusAndNextReviewDateIsNull(currentUserService.currentUserId(), ProgressStatus.MASTERED);
        List<WordProgress> legacy = new ArrayList<>();
        for (WordProgress p : unscheduled) {
            if (p.getReviewRound() == null) {
                p.setReviewRound(0);
                p.setNextReviewDate(today.plusDays(INTERVAL_DAYS[0]));
                legacy.add(p);
            }
        }
        if (!legacy.isEmpty()) {
            progressRepository.saveAll(legacy);
        }

        List<WordProgress> due = progressRepository
                .findByUserIdAndStatusAndNextReviewDateLessThanEqual(currentUserService.currentUserId(), ProgressStatus.MASTERED, today);
        due.sort(Comparator.comparing(WordProgress::getNextReviewDate));
        List<WordProgress> picked = due.stream().limit(DAILY_LIMIT).collect(Collectors.toList());

        Map<Long, Word> wordMap = wordRepository.findAllById(
                        picked.stream().map(WordProgress::getWordId).collect(Collectors.toList()))
                .stream().collect(Collectors.toMap(Word::getId, Function.identity()));

        ReviewVO vo = new ReviewVO();
        List<ReviewVO.ReviewWord> words = new ArrayList<>();
        for (WordProgress p : picked) {
            Word w = wordMap.get(p.getWordId());
            if (w == null) {
                continue; // 词库清理后可能缺词，跳过
            }
            ReviewVO.ReviewWord item = new ReviewVO.ReviewWord();
            item.setWordId(w.getId());
            item.setEnglish(w.getEnglish());
            item.setChinese(w.getChinese());
            item.setPhonetic(w.getPhonetic());
            words.add(item);
        }
        vo.setWords(words);
        vo.setCount(words.size());
        return vo;
    }

    /** 复习作答：只管轮次与排期；星星/错词本由前端 submitAnswer 复用现有逻辑 */
    @Transactional
    public void answer(Long wordId, boolean correct) {
        WordProgress progress = progressRepository.findByWordIdAndUserId(wordId, currentUserService.currentUserId())
                .orElseThrow(() -> new BusinessException("这个词还没有学习记录"));
        LocalDate today = LocalDate.now();
        if (correct) {
            int newRound = (progress.getReviewRound() == null ? 0 : progress.getReviewRound()) + 1;
            if (newRound >= MAX_ROUND) {
                progress.setReviewRound(MAX_ROUND);
                progress.setNextReviewDate(null); // 4 轮全过，毕业
            } else {
                progress.setReviewRound(newRound);
                progress.setNextReviewDate(today.plusDays(INTERVAL_DAYS[newRound]));
            }
        } else {
            progress.setReviewRound(0);
            progress.setNextReviewDate(today.plusDays(INTERVAL_DAYS[0])); // 从头重走间隔
        }
        progressRepository.save(progress);
    }
}
