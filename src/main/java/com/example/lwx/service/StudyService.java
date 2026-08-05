package com.example.lwx.service;

import com.example.lwx.dto.AnswerRequest;
import com.example.lwx.dto.AnswerResponse;
import com.example.lwx.dto.CardVO;
import com.example.lwx.entity.AnswerRecord;
import com.example.lwx.entity.ProgressStatus;
import com.example.lwx.entity.StudyMode;
import com.example.lwx.entity.UserProfile;
import com.example.lwx.entity.Word;
import com.example.lwx.entity.WordProgress;
import com.example.lwx.entity.WrongBook;
import com.example.lwx.exception.NotFoundException;
import com.example.lwx.repository.AnswerRecordRepository;
import com.example.lwx.repository.UserProfileRepository;
import com.example.lwx.repository.WordProgressRepository;
import com.example.lwx.repository.WordRepository;
import com.example.lwx.repository.WrongBookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StudyService {

    private static final int MASTER_CORRECT_COUNT = 5;
    private static final int MASTER_STREAK = 3;
    private static final int WRONG_RESOLVE_STREAK = 3;

    private final WordRepository wordRepository;
    private final WordProgressRepository progressRepository;
    private final AnswerRecordRepository answerRecordRepository;
    private final WrongBookRepository wrongBookRepository;
    private final UserProfileRepository userProfileRepository;
    private final CurrentUserService currentUserService;

    @Transactional
    public AnswerResponse answer(AnswerRequest request) {
        wordRepository.findById(request.getWordId())
                .orElseThrow(() -> new NotFoundException("单词不存在"));

        LocalDateTime now = LocalDateTime.now();
        // 1. 答题流水
        AnswerRecord record = new AnswerRecord();
        record.setWordId(request.getWordId());
        record.setUserId(currentUserService.currentUserId());
        record.setMode(request.getMode());
        record.setCorrect(request.getCorrect());
        record.setAnsweredAt(now);
        answerRecordRepository.save(record);

        // 2. 掌握度
        WordProgress progress = progressRepository
                .findByWordIdAndUserId(request.getWordId(), currentUserService.currentUserId())
                .orElseGet(() -> {
                    WordProgress p = new WordProgress();
                    p.setWordId(request.getWordId());
                    p.setUserId(currentUserService.currentUserId());
                    return p;
                });
        ProgressStatus beforeStatus = progress.getStatus();
        if (request.getCorrect()) {
            progress.setCorrectCount(progress.getCorrectCount() + 1);
            progress.setStreakCorrect(progress.getStreakCorrect() + 1);
        } else {
            progress.setWrongCount(progress.getWrongCount() + 1);
            progress.setStreakCorrect(0);
        }
        if (progress.getStatus() == ProgressStatus.MASTERED) {
            // 已掌握不降级，单元进度只涨不掉；遗忘由复习机制负责
        } else if (progress.getCorrectCount() >= MASTER_CORRECT_COUNT
                && progress.getStreakCorrect() >= MASTER_STREAK) {
            progress.setStatus(ProgressStatus.MASTERED);
            progress.setReviewRound(0);
            progress.setNextReviewDate(LocalDate.now().plusDays(3));
        } else {
            progress.setStatus(ProgressStatus.LEARNING);
        }
        progress.setLastStudyAt(now);
        progressRepository.save(progress);

        // 3. 错词本
        boolean wrongResolved = false;
        if (!request.getCorrect()) {
            WrongBook wrong = wrongBookRepository
                    .findByWordIdAndUserId(request.getWordId(), currentUserService.currentUserId())
                    .orElseGet(() -> {
                        WrongBook w = new WrongBook();
                        w.setWordId(request.getWordId());
                        w.setUserId(currentUserService.currentUserId());
                        return w;
                    });
            wrong.setWrongCount(wrong.getWrongCount() + 1);
            wrong.setStreakCorrect(0);
            wrong.setResolved(false);
            wrong.setResolvedAt(null);
            wrong.setLastWrongAt(now);
            wrongBookRepository.save(wrong);
        } else {
            WrongBook wrong = wrongBookRepository
                    .findByWordIdAndUserId(request.getWordId(), currentUserService.currentUserId())
                    .orElse(null);
            if (wrong != null && !wrong.getResolved()) {
                wrong.setStreakCorrect(wrong.getStreakCorrect() + 1);
                if (wrong.getStreakCorrect() >= WRONG_RESOLVE_STREAK) {
                    wrong.setResolved(true);
                    wrong.setResolvedAt(now);
                    wrongResolved = true;
                }
                wrongBookRepository.save(wrong);
            }
        }

        // 4. 星星 + 打卡
        UserProfile profile = getOrCreateProfile();
        int stars = calcStars(request.getMode(), request.getCorrect(), beforeStatus);
        profile.setTotalStars(profile.getTotalStars() + stars);
        checkin(profile);
        userProfileRepository.save(profile);

        AnswerResponse response = new AnswerResponse();
        response.setStarsEarned(stars);
        response.setTotalStars(profile.getTotalStars());
        response.setStreakDays(profile.getStreakDays());
        response.setWrongResolved(wrongResolved);
        return response;
    }

    /** 取单词卡组：未掌握（NEW/LEARNING）的词优先 */
    public List<CardVO> getCards(Integer grade, Integer semester, Integer unit, int count) {
        List<Word> words = wordRepository.findByGradeAndSemesterAndUnit(grade, semester, unit);
        Map<Long, WordProgress> progressMap = progressRepository.findByUserId(currentUserService.currentUserId())
                .stream().collect(Collectors.toMap(WordProgress::getWordId, p -> p));
        // 未掌握在前，已掌握在后
        words.sort(Comparator.comparingInt(w -> {
            WordProgress p = progressMap.get(w.getId());
            return p != null && p.getStatus() == ProgressStatus.MASTERED ? 1 : 0;
        }));
        return words.stream().limit(count).map(w -> {
            CardVO vo = new CardVO();
            vo.setWordId(w.getId());
            vo.setEnglish(w.getEnglish());
            vo.setChinese(w.getChinese());
            vo.setPhonetic(w.getPhonetic());
            WordProgress p = progressMap.get(w.getId());
            vo.setStatus(p == null ? "NEW" : p.getStatus().name());
            return vo;
        }).collect(Collectors.toList());
    }

    public UserProfile getOrCreateProfile() {
        return getOrCreateProfile(currentUserService.currentUserId());
    }

    /** 指定用户档案（管理员查看某学生时用），不存在则创建空档案 */
    public UserProfile getOrCreateProfile(Long userId) {
        return userProfileRepository.findById(userId).orElseGet(() -> {
            UserProfile p = new UserProfile();
            p.setId(userId);
            p.setNickname("小朋友");
            return userProfileRepository.save(p);
        });
    }

    /** 供其他模块（如数学）更新星星/打卡后持久化档案 */
    public UserProfile saveProfile(UserProfile profile) {
        return userProfileRepository.save(profile);
    }

    private int calcStars(StudyMode mode, boolean correct, ProgressStatus beforeStatus) {
        if (!correct || mode == StudyMode.CARD) {
            return 0;
        }
        // 已掌握的词复习/刷题不再得星，防止反复刷星；首次掌握的答对仍按模式计星
        if (beforeStatus == ProgressStatus.MASTERED) {
            return 0;
        }
        switch (mode) {
            case SPELLING: return 3;
            case LISTENING: return 2;
            default: return 1; // CHOICE
        }
    }

    private void checkin(UserProfile profile) {
        LocalDate today = LocalDate.now();
        LocalDate last = profile.getLastCheckinDate();
        if (today.equals(last)) {
            return;
        }
        if (today.minusDays(1).equals(last)) {
            profile.setStreakDays(profile.getStreakDays() + 1);
        } else {
            profile.setStreakDays(1);
        }
        profile.setLastCheckinDate(today);
    }
}
