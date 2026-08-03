package com.example.lwx.service;

import com.example.lwx.dto.WrongWordVO;
import com.example.lwx.entity.Word;
import com.example.lwx.entity.WrongBook;
import com.example.lwx.repository.WordRepository;
import com.example.lwx.repository.WrongBookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WrongBookService {

    private static final int RESOLVE_STREAK = 3;
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final WrongBookRepository wrongBookRepository;
    private final WordRepository wordRepository;
    private final CurrentUserService currentUserService;

    public List<WrongWordVO> listUnresolved() {
        return toVO(wrongBookRepository
                .findByUserIdAndResolvedFalse(currentUserService.currentUserId()));
    }

    /** 已消灭的历史错词，按消灭时间倒序 */
    public List<WrongWordVO> listResolved() {
        List<WrongWordVO> list = toVO(wrongBookRepository
                .findByUserIdAndResolvedTrue(currentUserService.currentUserId()));
        list.sort((a, b) -> String.valueOf(b.getResolvedAt()).compareTo(String.valueOf(a.getResolvedAt())));
        return list;
    }

    private List<WrongWordVO> toVO(List<WrongBook> wrongs) {
        List<Long> wordIds = wrongs.stream().map(WrongBook::getWordId).collect(Collectors.toList());
        Map<Long, Word> wordMap = wordRepository.findAllById(wordIds)
                .stream().collect(Collectors.toMap(Word::getId, Function.identity()));
        return wrongs.stream().map(wb -> {
            Word word = wordMap.get(wb.getWordId());
            WrongWordVO vo = new WrongWordVO();
            vo.setWordId(wb.getWordId());
            if (word != null) {
                vo.setEnglish(word.getEnglish());
                vo.setChinese(word.getChinese());
                vo.setPhonetic(word.getPhonetic());
            }
            vo.setWrongCount(wb.getWrongCount());
            vo.setRemainToResolve(Math.max(0, RESOLVE_STREAK - wb.getStreakCorrect()));
            vo.setResolved(Boolean.TRUE.equals(wb.getResolved()));
            if (wb.getResolvedAt() != null) {
                vo.setResolvedAt(wb.getResolvedAt().format(DATE_FMT));
            }
            return vo;
        }).collect(Collectors.toList());
    }
}
