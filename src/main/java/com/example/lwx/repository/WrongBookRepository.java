package com.example.lwx.repository;

import com.example.lwx.entity.WrongBook;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WrongBookRepository extends JpaRepository<WrongBook, Long> {
    Optional<WrongBook> findByWordIdAndUserId(Long wordId, Long userId);
    List<WrongBook> findByUserIdAndResolvedFalse(Long userId);
    /** 已消灭的历史错词 */
    List<WrongBook> findByUserIdAndResolvedTrue(Long userId);
}
