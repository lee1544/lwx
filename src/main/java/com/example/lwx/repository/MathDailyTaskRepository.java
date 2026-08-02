package com.example.lwx.repository;

import com.example.lwx.entity.MathDailyTask;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MathDailyTaskRepository extends JpaRepository<MathDailyTask, Long> {

    Optional<MathDailyTask> findTopByUserIdOrderByIdDesc(Long userId);

    List<MathDailyTask> findTop30ByUserIdOrderByIdDesc(Long userId);
}
