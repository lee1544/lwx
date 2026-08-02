package com.example.lwx.repository;

import com.example.lwx.entity.MathWrongProblem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MathWrongProblemRepository extends JpaRepository<MathWrongProblem, Long> {
    Optional<MathWrongProblem> findByProblemAndUserId(String problem, Long userId);
    List<MathWrongProblem> findByUserIdAndResolvedFalse(Long userId);
    /** 已消灭的历史错题 */
    List<MathWrongProblem> findByUserIdAndResolvedTrue(Long userId);
    List<MathWrongProblem> findTop10ByUserIdOrderByWrongCountDesc(Long userId);
}
