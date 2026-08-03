package com.example.lwx.service;

import com.example.lwx.dto.QuizOptionVO;
import com.example.lwx.dto.QuizQuestionVO;
import com.example.lwx.entity.Word;
import com.example.lwx.entity.WrongBook;
import com.example.lwx.exception.BusinessException;
import com.example.lwx.exception.NotFoundException;
import com.example.lwx.repository.WordRepository;
import com.example.lwx.repository.WrongBookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class QuizService {

    private final WordRepository wordRepository;
    private final WrongBookRepository wrongBookRepository;
    private final CurrentUserService currentUserService;

    /**
     * 出题。mode: choice/spelling/listening；scope=wrongbook 时忽略年级参数
     */
    public List<QuizQuestionVO> generate(String mode, String scope,
                                         Integer grade, Integer semester, Integer unit, int count) {
        List<Word> pool = new ArrayList<>(loadPool(scope, grade, semester, unit));
        if (pool.isEmpty()) {
            throw new NotFoundException("该范围内没有单词，换个范围试试吧");
        }
        Collections.shuffle(pool);
        List<Word> picked = pool.subList(0, Math.min(count, pool.size()));

        List<QuizQuestionVO> questions = new ArrayList<>();
        for (Word word : picked) {
            switch (mode) {
                case "choice":
                case "listening":
                    questions.add(buildChoiceQuestion(word));
                    break;
                case "spelling":
                    questions.add(buildSpellingQuestion(word));
                    break;
                default:
                    throw new BusinessException("不支持的模式: " + mode);
            }
        }
        return questions;
    }

    private List<Word> loadPool(String scope, Integer grade, Integer semester, Integer unit) {
        if ("wrongbook".equals(scope)) {
            List<Long> wordIds = wrongBookRepository
                    .findByUserIdAndResolvedFalse(currentUserService.currentUserId())
                    .stream().map(WrongBook::getWordId).collect(Collectors.toList());
            return wordRepository.findAllById(wordIds);
        }
        if (grade == null) {
            return wordRepository.findAll();
        }
        if (semester == null) {
            return wordRepository.findByGrade(grade);
        }
        if (unit == null) {
            return wordRepository.findByGradeAndSemester(grade, semester);
        }
        return wordRepository.findByGradeAndSemesterAndUnit(grade, semester, unit);
    }

    private QuizQuestionVO buildChoiceQuestion(Word word) {
        QuizQuestionVO q = new QuizQuestionVO();
        q.setWordId(word.getId());
        q.setEnglish(word.getEnglish());
        q.setPhonetic(word.getPhonetic());

        // 同年级取 3 个干扰项（排除自身，按中文过滤避免同义词撞答案）
        List<Word> sameGrade = wordRepository.findByGrade(word.getGrade()).stream()
                .filter(w -> !w.getId().equals(word.getId()))
                .filter(w -> !w.getChinese().equals(word.getChinese()))
                .collect(Collectors.toList());
        Collections.shuffle(sameGrade);
        List<QuizOptionVO> options = sameGrade.stream().limit(3)
                .map(w -> new QuizOptionVO(w.getId(), w.getEnglish(), w.getChinese()))
                .collect(Collectors.toList());
        options.add(new QuizOptionVO(word.getId(), word.getEnglish(), word.getChinese()));
        Collections.shuffle(options);
        q.setOptions(options);
        return q;
    }

    private QuizQuestionVO buildSpellingQuestion(Word word) {
        QuizQuestionVO q = new QuizQuestionVO();
        q.setWordId(word.getId());
        q.setEnglish(word.getEnglish());
        q.setChinese(word.getChinese());
        q.setFirstLetter(word.getEnglish().substring(0, 1));
        q.setWordLength(word.getEnglish().length());
        return q;
    }
}
