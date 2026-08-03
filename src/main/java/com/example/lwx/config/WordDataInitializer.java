package com.example.lwx.config;

import com.example.lwx.entity.Word;
import com.example.lwx.repository.WordRepository;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.InputStreamReader;
import java.io.Reader;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 启动时导入/同步词库种子数据（增量幂等）：
 * 以「年级-学期-单元-单词」为唯一键，新词插入，已有词同步单元/释义/音标，
 * 不删除任何已有词（避免破坏答题记录外键）。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class WordDataInitializer implements CommandLineRunner {

    private static final String[] SEED_FILES = {
            "data/words_grade0.json", "data/words_grade4.json", "data/words_grade5.json", "data/words_grade6.json"
    };

    private final WordRepository wordRepository;

    @Override
    public void run(String... args) throws Exception {
        Gson gson = new Gson();
        Type listType = new TypeToken<List<Word>>() {}.getType();
        List<Word> seed = new ArrayList<>();
        for (String file : SEED_FILES) {
            try (Reader reader = new InputStreamReader(
                    new ClassPathResource(file).getInputStream(), StandardCharsets.UTF_8)) {
                List<Word> words = gson.fromJson(reader, listType);
                seed.addAll(words);
            }
        }
        // 已有词索引：年级-学期-单词（小写）
        Map<String, Word> existing = new HashMap<>();
        for (Word w : wordRepository.findAll()) {
            existing.put(keyOf(w), w);
        }
        LocalDateTime now = LocalDateTime.now();
        List<Word> toSave = new ArrayList<>();
        int added = 0, updated = 0;
        for (Word w : seed) {
            Word old = existing.get(keyOf(w));
            if (old == null) {
                w.setCreatedAt(now);
                toSave.add(w);
                added++;
            } else if (!Objects.equals(old.getUnit(), w.getUnit())
                    || !Objects.equals(old.getChinese(), w.getChinese())
                    || !Objects.equals(old.getPhonetic(), w.getPhonetic())
                    || !Objects.equals(old.getExample(), w.getExample())) {
                old.setUnit(w.getUnit());
                old.setChinese(w.getChinese());
                old.setPhonetic(w.getPhonetic());
                old.setExample(w.getExample());
                toSave.add(old);
                updated++;
            }
        }
        if (toSave.isEmpty()) {
            log.info("词库已是最新，无需同步（共 {} 个单词）", existing.size());
            return;
        }
        wordRepository.saveAll(toSave);
        log.info("词库同步完成：新增 {} 个，更新 {} 个，当前共 {} 个单词",
                added, updated, wordRepository.count());
    }

    private String keyOf(Word w) {
        return w.getGrade() + "-" + w.getSemester() + "-" + w.getUnit() + "-" + w.getEnglish().trim().toLowerCase();
    }
}
