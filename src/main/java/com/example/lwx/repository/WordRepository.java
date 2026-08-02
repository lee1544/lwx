package com.example.lwx.repository;

import com.example.lwx.entity.Word;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WordRepository extends JpaRepository<Word, Long> {
    List<Word> findByGrade(Integer grade);
    List<Word> findByGradeAndSemester(Integer grade, Integer semester);
    List<Word> findByGradeAndSemesterAndUnit(Integer grade, Integer semester, Integer unit);
}
