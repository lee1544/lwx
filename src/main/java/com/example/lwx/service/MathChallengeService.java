package com.example.lwx.service;

import com.example.lwx.dto.MathChallengeVO;
import com.example.lwx.dto.MathProblemVO;
import com.example.lwx.entity.MathDailyTask;
import com.example.lwx.entity.MathProblemType;
import com.example.lwx.entity.UserProfile;
import com.example.lwx.exception.BusinessException;
import com.example.lwx.repository.MathDailyTaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 口算闯关：每组固定 10 题（三种题型混合，难度 2），全对过关，防跳关，可连开下一组。
 * 逐题作答仍走 /api/math/answer（记流水/错题本/星星/打卡），本服务只负责成组、进度与过关奖励。
 */
@Service
@RequiredArgsConstructor
public class MathChallengeService {

    private static final int CHALLENGE_LEVEL = 2;
    /** 全对奖励 / 有错但完成奖励 */
    private static final int BONUS_PERFECT = 5;
    private static final int BONUS_NORMAL = 3;
    /** 10 题的题型编排：小数×4、整数×3、巧算×3，随后打乱 */
    private static final MathProblemType[] COMPOSITION = {
            MathProblemType.DECIMAL, MathProblemType.DECIMAL, MathProblemType.DECIMAL, MathProblemType.DECIMAL,
            MathProblemType.INTEGER, MathProblemType.INTEGER, MathProblemType.INTEGER,
            MathProblemType.SMART, MathProblemType.SMART, MathProblemType.SMART
    };
    private static final String FIELD_SEP = "\u0001";
    private static final String ITEM_SEP = "\u0002";

    private final MathProblemGenerator generator;
    private final MathDailyTaskRepository repository;
    private final StudyService studyService;
    private final CurrentUserService currentUserService;

    /** 取当前闯关组（最新一组），一组都没有则生成第 1 组 */
    @Transactional
    public MathChallengeVO getCurrent() {
        MathDailyTask task = repository.findTopByUserIdOrderByIdDesc(currentUserService.currentUserId())
                .orElseGet(() -> createTask(1));
        return toVO(task);
    }

    /** 开启下一组：必须先完成当前组 */
    @Transactional
    public MathChallengeVO next() {
        MathDailyTask latest = repository.findTopByUserIdOrderByIdDesc(currentUserService.currentUserId()).orElse(null);
        if (latest != null && !Boolean.TRUE.equals(latest.getCompleted())) {
            throw new BusinessException("先闯过当前一关再开下一关哦");
        }
        int nextNo = latest == null ? 1 : (latest.getTaskNo() == null ? 1 : latest.getTaskNo()) + 1;
        return toVO(createTask(nextNo));
    }

    /** 完成当前闯关组：记录答错题下标，发过关奖励星星 */
    @Transactional
    public Map<String, Object> complete(List<Integer> wrongIndexes) {
        MathDailyTask task = repository.findTopByUserIdOrderByIdDesc(currentUserService.currentUserId())
                .orElseThrow(() -> new BusinessException("闯关还没开始哦"));
        if (Boolean.TRUE.equals(task.getCompleted())) {
            throw new BusinessException("这一关已经闯过啦");
        }
        int size = parseItems(task.getProblems()).size();
        List<Integer> wrong = wrongIndexes == null ? Collections.emptyList()
                : wrongIndexes.stream().filter(i -> i != null && i >= 0 && i < size)
                .distinct().collect(Collectors.toList());
        task.setWrongIndexes(joinInts(wrong));
        task.setCompleted(true);
        task.setCompletedAt(LocalDateTime.now());
        repository.save(task);

        int bonus = wrong.isEmpty() ? BONUS_PERFECT : BONUS_NORMAL;
        UserProfile profile = studyService.getOrCreateProfile();
        profile.setMathTotalStars(profile.getMathTotalStars() + bonus);
        studyService.saveProfile(profile);

        Map<String, Object> result = new HashMap<>();
        result.put("bonusStars", bonus);
        result.put("totalStars", profile.getMathTotalStars());
        result.put("perfect", wrong.isEmpty());
        return result;
    }

    /** 最近 30 组闯关历史，新组在前 */
    public List<MathChallengeVO> history() {
        return repository.findTop30ByUserIdOrderByIdDesc(currentUserService.currentUserId())
                .stream().map(this::toVO).collect(Collectors.toList());
    }

    private MathDailyTask createTask(int taskNo) {
        List<MathProblemType> types = new ArrayList<>();
        Collections.addAll(types, COMPOSITION);
        Collections.shuffle(types);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < types.size(); i++) {
            MathProblemVO p = generator.generate(types.get(i), CHALLENGE_LEVEL);
            if (i > 0) {
                sb.append(ITEM_SEP);
            }
            sb.append(p.getProblem()).append(FIELD_SEP)
              .append(p.getAnswer()).append(FIELD_SEP)
              .append(p.getType()).append(FIELD_SEP)
              .append(p.getLevel());
        }

        MathDailyTask task = new MathDailyTask();
        task.setUserId(currentUserService.currentUserId());
        task.setTaskNo(taskNo);
        task.setTaskDate(LocalDate.now());
        task.setProblems(sb.toString());
        task.setCreatedAt(LocalDateTime.now());
        return repository.save(task);
    }

    private MathChallengeVO toVO(MathDailyTask task) {
        List<MathChallengeVO.Item> items = parseItems(task.getProblems());
        Set<Integer> wrongIdx = new HashSet<>(parseInts(task.getWrongIndexes()));
        for (int i = 0; i < items.size(); i++) {
            items.get(i).setWrong(wrongIdx.contains(i));
        }
        MathChallengeVO vo = new MathChallengeVO();
        vo.setId(task.getId());
        vo.setTaskNo(task.getTaskNo() == null ? 1 : task.getTaskNo());
        vo.setTaskDate(task.getTaskDate());
        vo.setCompleted(task.getCompleted());
        vo.setProblems(items);
        return vo;
    }

    private List<MathChallengeVO.Item> parseItems(String s) {
        List<MathChallengeVO.Item> list = new ArrayList<>();
        if (s == null || s.isEmpty()) {
            return list;
        }
        for (String raw : s.split(ITEM_SEP)) {
            if (raw.isEmpty()) {
                continue;
            }
            String[] f = raw.split(FIELD_SEP, -1);
            if (f.length < 4) {
                continue;
            }
            MathChallengeVO.Item item = new MathChallengeVO.Item();
            item.setProblem(f[0]);
            item.setAnswer(f[1]);
            item.setType(f[2]);
            item.setLevel(safeInt(f[3]));
            list.add(item);
        }
        return list;
    }

    private int safeInt(String s) {
        try {
            return Integer.parseInt(s.trim());
        } catch (NumberFormatException e) {
            return CHALLENGE_LEVEL;
        }
    }

    private List<Integer> parseInts(String s) {
        List<Integer> list = new ArrayList<>();
        if (s == null || s.isEmpty()) {
            return list;
        }
        for (String x : s.split(",")) {
            String t = x.trim();
            if (!t.isEmpty()) {
                try {
                    list.add(Integer.parseInt(t));
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return list;
    }

    private String joinInts(List<Integer> ids) {
        return ids.stream().map(String::valueOf).collect(Collectors.joining(","));
    }
}
