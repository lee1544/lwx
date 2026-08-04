package com.example.lwx.repository;

import com.example.lwx.entity.AnswerRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface AnswerRecordRepository extends JpaRepository<AnswerRecord, Long> {
    List<AnswerRecord> findByUserIdAndAnsweredAtBetween(Long userId, LocalDateTime start, LocalDateTime end);
    /** 该用户全部答题记录（按时间倒序） */
    List<AnswerRecord> findByUserIdOrderByAnsweredAtDesc(Long userId);
    long countByUserId(Long userId);
    long countByUserIdAndCorrectTrue(Long userId);
    /** 某个时间点之前已答过的词 id（去重），用于判定"新学" */
    @Query("select distinct r.wordId from AnswerRecord r where r.userId = :userId and r.answeredAt < :time")
    List<Long> findDistinctWordIdByUserIdAndAnsweredAtBefore(@Param("userId") Long userId, @Param("time") LocalDateTime time);
    /** 全部答题时间（用于按天统计打卡历史） */
    @Query("select r.answeredAt from AnswerRecord r where r.userId = :userId order by r.answeredAt desc")
    List<LocalDateTime> findAnsweredTimesByUserId(@Param("userId") Long userId);
}
