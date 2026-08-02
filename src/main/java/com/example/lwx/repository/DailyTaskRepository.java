package com.example.lwx.repository;

import com.example.lwx.entity.DailyTask;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DailyTaskRepository extends JpaRepository<DailyTask, Long> {

    Optional<DailyTask> findTopByUserIdOrderByIdDesc(Long userId);

    List<DailyTask> findByUserIdAndCompletedTrue(Long userId);

    List<DailyTask> findTop30ByUserIdOrderByIdDesc(Long userId);
}
