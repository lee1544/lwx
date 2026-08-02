package com.example.lwx.repository;

import com.example.lwx.entity.MathAnswerLog;
import com.example.lwx.entity.MathProblemType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface MathAnswerLogRepository extends JpaRepository<MathAnswerLog, Long> {
    List<MathAnswerLog> findByUserIdAndAnsweredAtBetween(Long userId, LocalDateTime start, LocalDateTime end);
    long countByUserId(Long userId);
    long countByUserIdAndCorrectTrue(Long userId);
    long countByUserIdAndType(Long userId, MathProblemType type);
    long countByUserIdAndTypeAndCorrectTrue(Long userId, MathProblemType type);
    /** 全部答题时间（用于按天统计打卡历史） */
    @Query("select l.answeredAt from MathAnswerLog l where l.userId = :userId order by l.answeredAt desc")
    List<LocalDateTime> findAnsweredTimesByUserId(@Param("userId") Long userId);
}
