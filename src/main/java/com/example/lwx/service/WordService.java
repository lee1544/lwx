package com.example.lwx.service;

import com.example.lwx.entity.Word;
import com.example.lwx.repository.WordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WordService {

    private final WordRepository wordRepository;

    public List<Word> list(Integer grade, Integer semester, Integer unit) {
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
}
