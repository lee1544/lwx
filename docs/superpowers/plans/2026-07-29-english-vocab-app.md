# 小学英语背单词应用实现计划

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 在 lwx 项目中构建一个前后端一体的小学英语背单词 Web 应用（单词卡/选择题/拼写/听音辨词 + 星星积分/错词本/打卡）。

**Architecture:** Spring Boot 单体应用，分层结构（web/service/repository/entity）沿用 content_review_platform 风格；MySQL 存储，词库种子 JSON 启动时自动导入；前端为 `resources/static` 下的原生 HTML+CSS+JS 页面，发音用浏览器 `speechSynthesis`。

**Tech Stack:** Spring Boot 2.6.13、Java 8、Spring Data JPA、Druid、MySQL 8、Lombok、Gson。

**注意：** 本项目未启用 git，且本期不写单元测试（均为用户决定）；各任务以编译通过 + 最终手工验收为检查点。设计文档见 `docs/superpowers/specs/2026-07-29-english-vocab-app-design.md`。

**规格补充说明：** 为实现"最近连续 3 次答对"判定，`word_progress` 表增加 `streak_correct` 字段（设计文档 §3 的合理细化）。

---

## 文件结构总览

```
lwx/
├── pom.xml                                          # 重写（Task 1）
├── .gitignore                                       # 新建（Task 1）
├── src/main/java/com/example/lwx/
│   ├── LwxApplication.java                          # Task 1
│   ├── exception/ApiResponse.java                   # Task 2
│   ├── exception/BusinessException.java             # Task 2
│   ├── exception/NotFoundException.java             # Task 2
│   ├── exception/GlobalExceptionHandler.java        # Task 2
│   ├── entity/StudyMode.java                        # Task 3
│   ├── entity/ProgressStatus.java                   # Task 3
│   ├── entity/Word.java                             # Task 3
│   ├── entity/WordProgress.java                     # Task 3
│   ├── entity/AnswerRecord.java                     # Task 3
│   ├── entity/WrongBook.java                        # Task 3
│   ├── entity/UserProfile.java                      # Task 3
│   ├── repository/*.java（5 个）                     # Task 3
│   ├── config/WordDataInitializer.java              # Task 4
│   ├── dto/AnswerRequest.java                       # Task 5
│   ├── dto/AnswerResponse.java                      # Task 5
│   ├── service/StudyService.java                    # Task 5（answer）+ Task 7（cards）
│   ├── dto/QuizQuestionVO.java、QuizOptionVO.java   # Task 6
│   ├── service/QuizService.java                     # Task 6
│   ├── dto/CardVO.java、UnitProgressVO.java、DashboardVO.java、WrongWordVO.java  # Task 7
│   ├── service/WordService.java                     # Task 7
│   ├── service/DashboardService.java                # Task 7
│   ├── service/WrongBookService.java                # Task 7
│   └── web/*.java（5 个 Controller）                 # Task 7
└── src/main/resources/
    ├── application.properties                       # Task 1
    ├── application-dev.properties                   # Task 1
    ├── data/words_grade{4,5,6}.json                 # Task 4
    └── static/
        ├── css/style.css                            # Task 8
        ├── js/common.js                             # Task 8
        ├── index.html                               # Task 8
        ├── study.html                               # Task 9
        ├── quiz.html                                # Task 9
        ├── spelling.html                            # Task 10
        └── wrongbook.html                           # Task 10
```

删除：`src/main/java/com/example/Main.java`（脚手架残留）。

---

### Task 1: 项目骨架与配置

**Files:**
- Modify: `pom.xml`（整体重写）
- Create: `src/main/java/com/example/lwx/LwxApplication.java`
- Create: `src/main/resources/application.properties`
- Create: `src/main/resources/application-dev.properties`
- Create: `.gitignore`
- Delete: `src/main/java/com/example/Main.java`

- [ ] **Step 1: 重写 pom.xml**（沿用 CRP 结构，Java 17，裁掉 Security/OSS/Tika/易盾/DeepSeek）

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    <groupId>com.example</groupId>
    <artifactId>lwx</artifactId>
    <version>1.0-SNAPSHOT</version>
    <name>lwx</name>
    <description>小学英语背单词应用</description>
    <properties>
        <java.version>1.8</java.version>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
        <project.reporting.outputEncoding>UTF-8</project.reporting.outputEncoding>
        <spring-boot.version>2.6.13</spring-boot.version>
    </properties>
    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-jpa</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-validation</artifactId>
        </dependency>
        <dependency>
            <groupId>com.alibaba</groupId>
            <artifactId>druid-spring-boot-starter</artifactId>
            <version>1.2.20</version>
        </dependency>
        <dependency>
            <groupId>com.mysql</groupId>
            <artifactId>mysql-connector-j</artifactId>
            <version>8.0.33</version>
        </dependency>
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <scope>provided</scope>
        </dependency>
        <dependency>
            <groupId>com.google.code.gson</groupId>
            <artifactId>gson</artifactId>
            <version>2.8.9</version>
        </dependency>
    </dependencies>
    <dependencyManagement>
        <dependencies>
            <dependency>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-dependencies</artifactId>
                <version>${spring-boot.version}</version>
                <type>pom</type>
                <scope>import</scope>
            </dependency>
        </dependencies>
    </dependencyManagement>
    <build>
        <plugins>
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-compiler-plugin</artifactId>
                <version>3.8.0</version>
                <configuration>
                    <source>${java.version}</source>
                    <target>${java.version}</target>
                    <encoding>UTF-8</encoding>
                </configuration>
            </plugin>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
                <version>${spring-boot.version}</version>
                <configuration>
                    <mainClass>com.example.lwx.LwxApplication</mainClass>
                </configuration>
                <executions>
                    <execution>
                        <id>repackage</id>
                        <goals><goal>repackage</goal></goals>
                    </execution>
                </executions>
            </plugin>
        </plugins>
    </build>
</project>
```

- [ ] **Step 2: 删除 `src/main/java/com/example/Main.java`，创建启动类**

`src/main/java/com/example/lwx/LwxApplication.java`：

```java
package com.example.lwx;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class LwxApplication {
    public static void main(String[] args) {
        SpringApplication.run(LwxApplication.class, args);
    }
}
```

- [ ] **Step 3: 创建配置文件**

`src/main/resources/application.properties`（环境变量注入风格，同 CRP）：

```properties
server.port=8081
spring.profiles.active=${SPRING_PROFILES_ACTIVE:dev}
#数据库配置
spring.datasource.type=com.alibaba.druid.pool.DruidDataSource
spring.datasource.druid.driver-class-name=com.mysql.cj.jdbc.Driver
spring.datasource.url=${DB_URL:}
spring.datasource.username=${DB_USERNAME:}
spring.datasource.password=${DB_PASSWORD:}
spring.datasource.druid.initial-size=5
spring.datasource.druid.min-idle=5
spring.datasource.druid.max-active=20
spring.datasource.druid.max-wait=60000
spring.datasource.druid.test-while-idle=true
spring.datasource.druid.validation-query=select 1
# JPA
spring.jpa.hibernate.ddl-auto=update
spring.jpa.open-in-view=false
```

`src/main/resources/application-dev.properties`：

```properties
spring.datasource.url=${DB_URL:jdbc:mysql://localhost:3306/lwx?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai&createDatabaseIfNotExist=true}
spring.datasource.username=${DB_USERNAME:root}
spring.datasource.password=${DB_PASSWORD:}
spring.jpa.show-sql=true
```

注意：生产配置 `application-prod.properties` 部署时另行创建，必须放 `src/main/resources/` 根目录且加入 `.gitignore`，严禁放 static/ 目录。

- [ ] **Step 4: 创建 `.gitignore`**

```gitignore
target/
*.class
.idea/
*.iml
.vscode/
src/main/resources/application-prod.properties
```

- [ ] **Step 5: 编译验证**

Run: `mvn -f E:\workspace\lwx\pom.xml compile`
Expected: BUILD SUCCESS

---

### Task 2: 统一响应与全局异常处理

**Files:**
- Create: `src/main/java/com/example/lwx/exception/ApiResponse.java`
- Create: `src/main/java/com/example/lwx/exception/BusinessException.java`
- Create: `src/main/java/com/example/lwx/exception/NotFoundException.java`
- Create: `src/main/java/com/example/lwx/exception/GlobalExceptionHandler.java`

- [ ] **Step 1: 创建 ApiResponse**

```java
package com.example.lwx.exception;

import lombok.Data;

@Data
public class ApiResponse<T> {
    private int code;
    private String message;
    private T data;

    public static <T> ApiResponse<T> success(T data) {
        ApiResponse<T> r = new ApiResponse<>();
        r.setCode(200);
        r.setMessage("success");
        r.setData(data);
        return r;
    }

    public static <T> ApiResponse<T> error(int code, String message) {
        ApiResponse<T> r = new ApiResponse<>();
        r.setCode(code);
        r.setMessage(message);
        return r;
    }
}
```

- [ ] **Step 2: 创建异常类**

`BusinessException.java`：

```java
package com.example.lwx.exception;

public class BusinessException extends RuntimeException {
    public BusinessException(String message) {
        super(message);
    }
}
```

`NotFoundException.java`：

```java
package com.example.lwx.exception;

public class NotFoundException extends RuntimeException {
    public NotFoundException(String message) {
        super(message);
    }
}
```

- [ ] **Step 3: 创建 GlobalExceptionHandler**

```java
package com.example.lwx.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(NotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ApiResponse<Void> handleNotFound(NotFoundException e) {
        return ApiResponse.error(404, e.getMessage());
    }

    @ExceptionHandler(BusinessException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiResponse<Void> handleBusiness(BusinessException e) {
        return ApiResponse.error(400, e.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiResponse<Void> handleValidation(MethodArgumentNotValidException e) {
        FieldError fieldError = e.getBindingResult().getFieldError();
        String msg = fieldError == null ? "参数错误" : fieldError.getField() + " " + fieldError.getDefaultMessage();
        return ApiResponse.error(400, msg);
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ApiResponse<Void> handleOther(Exception e) {
        log.error("系统异常", e);
        return ApiResponse.error(500, "系统繁忙，请稍后再试");
    }
}
```

- [ ] **Step 4: 编译验证**

Run: `mvn -f E:\workspace\lwx\pom.xml compile`
Expected: BUILD SUCCESS

---

### Task 3: 实体与 Repository

**Files:**
- Create: `src/main/java/com/example/lwx/entity/StudyMode.java`
- Create: `src/main/java/com/example/lwx/entity/ProgressStatus.java`
- Create: `src/main/java/com/example/lwx/entity/Word.java`
- Create: `src/main/java/com/example/lwx/entity/WordProgress.java`
- Create: `src/main/java/com/example/lwx/entity/AnswerRecord.java`
- Create: `src/main/java/com/example/lwx/entity/WrongBook.java`
- Create: `src/main/java/com/example/lwx/entity/UserProfile.java`
- Create: `src/main/java/com/example/lwx/repository/WordRepository.java`
- Create: `src/main/java/com/example/lwx/repository/WordProgressRepository.java`
- Create: `src/main/java/com/example/lwx/repository/AnswerRecordRepository.java`
- Create: `src/main/java/com/example/lwx/repository/WrongBookRepository.java`
- Create: `src/main/java/com/example/lwx/repository/UserProfileRepository.java`

- [ ] **Step 1: 创建枚举**

`StudyMode.java`：

```java
package com.example.lwx.entity;

/** 学习模式：单词卡/选择题/拼写/听音辨词 */
public enum StudyMode {
    CARD, CHOICE, SPELLING, LISTENING
}
```

`ProgressStatus.java`：

```java
package com.example.lwx.entity;

/** 单词掌握状态 */
public enum ProgressStatus {
    NEW, LEARNING, MASTERED
}
```

- [ ] **Step 2: 创建实体**

`Word.java`：

```java
package com.example.lwx.entity;

import lombok.Data;

import javax.persistence.*;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "word", indexes = {
        @Index(name = "idx_word_scope", columnList = "grade,semester,unit")
})
public class Word {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    /** 年级：4/5/6 */
    private Integer grade;
    /** 学期：1=上册 2=下册 */
    private Integer semester;
    /** 单元号 */
    private Integer unit;
    @Column(length = 64, nullable = false)
    private String english;
    @Column(length = 128, nullable = false)
    private String chinese;
    @Column(length = 64)
    private String phonetic;
    /** 例句（二期 AI 生成预留） */
    @Column(length = 255)
    private String example;
    private LocalDateTime createdAt;
}
```

`WordProgress.java`：

```java
package com.example.lwx.entity;

import lombok.Data;

import javax.persistence.*;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "word_progress", uniqueConstraints = {
        @UniqueConstraint(name = "uk_word_user", columnNames = {"word_id", "user_id"})
})
public class WordProgress {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "word_id", nullable = false)
    private Long wordId;
    /** 预留多用户，当前固定 1 */
    @Column(name = "user_id", nullable = false)
    private Long userId = 1L;
    @Enumerated(EnumType.STRING)
    @Column(length = 16, nullable = false)
    private ProgressStatus status = ProgressStatus.NEW;
    private Integer correctCount = 0;
    private Integer wrongCount = 0;
    /** 最近连续答对次数，用于 MASTERED 判定 */
    private Integer streakCorrect = 0;
    private LocalDateTime lastStudyAt;
}
```

`AnswerRecord.java`：

```java
package com.example.lwx.entity;

import lombok.Data;

import javax.persistence.*;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "answer_record", indexes = {
        @Index(name = "idx_answer_user_time", columnList = "user_id,answered_at")
})
public class AnswerRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "word_id", nullable = false)
    private Long wordId;
    @Column(name = "user_id", nullable = false)
    private Long userId = 1L;
    @Enumerated(EnumType.STRING)
    @Column(length = 16, nullable = false)
    private StudyMode mode;
    @Column(nullable = false)
    private Boolean correct;
    @Column(name = "answered_at")
    private LocalDateTime answeredAt;
}
```

`WrongBook.java`：

```java
package com.example.lwx.entity;

import lombok.Data;

import javax.persistence.*;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "wrong_book", uniqueConstraints = {
        @UniqueConstraint(name = "uk_wrong_word_user", columnNames = {"word_id", "user_id"})
})
public class WrongBook {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "word_id", nullable = false)
    private Long wordId;
    @Column(name = "user_id", nullable = false)
    private Long userId = 1L;
    private Integer wrongCount = 0;
    /** 入本后连续答对次数，达到 3 次自动消灭 */
    private Integer streakCorrect = 0;
    private Boolean resolved = false;
    private LocalDateTime lastWrongAt;
}
```

`UserProfile.java`：

```java
package com.example.lwx.entity;

import lombok.Data;

import javax.persistence.*;
import java.time.LocalDate;

@Data
@Entity
@Table(name = "user_profile")
public class UserProfile {
    @Id
    private Long id;
    @Column(length = 32)
    private String nickname;
    private Integer totalStars = 0;
    private Integer streakDays = 0;
    private LocalDate lastCheckinDate;
}
```

- [ ] **Step 3: 创建 Repository**

`WordRepository.java`：

```java
package com.example.lwx.repository;

import com.example.lwx.entity.Word;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WordRepository extends JpaRepository<Word, Long> {
    List<Word> findByGrade(Integer grade);
    List<Word> findByGradeAndSemester(Integer grade, Integer semester);
    List<Word> findByGradeAndSemesterAndUnit(Integer grade, Integer semester, Integer unit);
}
```

`WordProgressRepository.java`：

```java
package com.example.lwx.repository;

import com.example.lwx.entity.WordProgress;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WordProgressRepository extends JpaRepository<WordProgress, Long> {
    Optional<WordProgress> findByWordIdAndUserId(Long wordId, Long userId);
    List<WordProgress> findByUserId(Long userId);
}
```

`AnswerRecordRepository.java`：

```java
package com.example.lwx.repository;

import com.example.lwx.entity.AnswerRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface AnswerRecordRepository extends JpaRepository<AnswerRecord, Long> {
    List<AnswerRecord> findByUserIdAndAnsweredAtBetween(Long userId, LocalDateTime start, LocalDateTime end);
}
```

`WrongBookRepository.java`：

```java
package com.example.lwx.repository;

import com.example.lwx.entity.WrongBook;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WrongBookRepository extends JpaRepository<WrongBook, Long> {
    Optional<WrongBook> findByWordIdAndUserId(Long wordId, Long userId);
    List<WrongBook> findByUserIdAndResolvedFalse(Long userId);
}
```

`UserProfileRepository.java`：

```java
package com.example.lwx.repository;

import com.example.lwx.entity.UserProfile;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserProfileRepository extends JpaRepository<UserProfile, Long> {
}
```

- [ ] **Step 4: 编译验证**

Run: `mvn -f E:\workspace\lwx\pom.xml compile`
Expected: BUILD SUCCESS

---

### Task 4: 词库种子数据与启动导入

**Files:**
- Create: `src/main/resources/data/words_grade4.json`
- Create: `src/main/resources/data/words_grade5.json`
- Create: `src/main/resources/data/words_grade6.json`
- Create: `src/main/java/com/example/lwx/config/WordDataInitializer.java`

- [ ] **Step 1: 整理词库 JSON**

三个文件结构相同，按 PEP 教材上下册、单元分组。格式示例（`words_grade4.json` 片段，实施时需补全整册词汇，四/五/六年级合计约 500 词，含音标）：

```json
[
  {"grade": 4, "semester": 1, "unit": 1, "english": "classroom", "chinese": "教室", "phonetic": "/ˈklɑːsruːm/"},
  {"grade": 4, "semester": 1, "unit": 1, "english": "window", "chinese": "窗户", "phonetic": "/ˈwɪndəʊ/"},
  {"grade": 4, "semester": 1, "unit": 1, "english": "blackboard", "chinese": "黑板", "phonetic": "/ˈblækbɔːd/"},
  {"grade": 4, "semester": 1, "unit": 2, "english": "schoolbag", "chinese": "书包", "phonetic": "/ˈskuːlbæɡ/"}
]
```

词汇范围要求：
- 四年级上册：Unit 1-6（教室物品、书包文具、朋友描述、家居、家庭成员、职业）
- 四年级下册：Unit 1-6（学校设施、时间、衣服、天气、农场、数字购物）
- 五年级上册：Unit 1-6（老师描述、星期、食物、才艺、房间、自然景物）
- 五年级下册：Unit 1-6（日常作息、季节、月份、生日、动词ing、野营）
- 六年级上册：Unit 1-6（方位交通、出行方式、周末计划、爱好、职业、情绪）
- 六年级下册：Unit 1-4（形容词比较级、过去式活动、旅行、变化）

- [ ] **Step 2: 创建 WordDataInitializer**

```java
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
import java.util.List;

/**
 * 启动时导入词库种子数据：word 表为空则导入，否则跳过（幂等）
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class WordDataInitializer implements CommandLineRunner {

    private static final String[] SEED_FILES = {
            "data/words_grade4.json", "data/words_grade5.json", "data/words_grade6.json"
    };

    private final WordRepository wordRepository;

    @Override
    public void run(String... args) throws Exception {
        if (wordRepository.count() > 0) {
            log.info("词库已存在，跳过种子数据导入");
            return;
        }
        Gson gson = new Gson();
        Type listType = new TypeToken<List<Word>>() {}.getType();
        List<Word> all = new ArrayList<>();
        for (String file : SEED_FILES) {
            try (Reader reader = new InputStreamReader(
                    new ClassPathResource(file).getInputStream(), StandardCharsets.UTF_8)) {
                List<Word> words = gson.fromJson(reader, listType);
                all.addAll(words);
            }
        }
        LocalDateTime now = LocalDateTime.now();
        all.forEach(w -> w.setCreatedAt(now));
        wordRepository.saveAll(all);
        log.info("词库种子数据导入完成，共 {} 个单词", all.size());
    }
}
```

- [ ] **Step 3: 编译并启动验证**

Run: `mvn -f E:\workspace\lwx\pom.xml compile`
Expected: BUILD SUCCESS

启动应用（需本地 MySQL 就绪）：`mvn -f E:\workspace\lwx\pom.xml spring-boot:run`
Expected: 日志出现"词库种子数据导入完成"；再次重启出现"词库已存在，跳过种子数据导入"。

---

### Task 5: 答题核心逻辑（StudyService.answer）

**Files:**
- Create: `src/main/java/com/example/lwx/dto/AnswerRequest.java`
- Create: `src/main/java/com/example/lwx/dto/AnswerResponse.java`
- Create: `src/main/java/com/example/lwx/service/StudyService.java`

业务规则（设计文档 §4）：
- 星星：CARD 不给星；CHOICE/LISTENING 答对 +1；SPELLING 答对 +2；答错不扣
- 打卡：当天首次答题打卡；last_checkin_date=昨天则 streak+1，更早则重置 1，当天不变
- 掌握度：首答 NEW→LEARNING；correct_count≥5 且 streak_correct≥3 →MASTERED；MASTERED 答错回 LEARNING
- 错词本：答错入本/累计；入本后连续答对 3 次 resolved=true

- [ ] **Step 1: 创建 DTO**

`AnswerRequest.java`：

```java
package com.example.lwx.dto;

import com.example.lwx.entity.StudyMode;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class AnswerRequest {
    @NotNull(message = "单词ID不能为空")
    private Long wordId;
    @NotNull(message = "学习模式不能为空")
    private StudyMode mode;
    @NotNull(message = "答题结果不能为空")
    private Boolean correct;
}
```

`AnswerResponse.java`：

```java
package com.example.lwx.dto;

import lombok.Data;

@Data
public class AnswerResponse {
    /** 本次获得星星数 */
    private int starsEarned;
    /** 最新总星星数 */
    private int totalStars;
    /** 连续打卡天数 */
    private int streakDays;
    /** 该词是否已被"消灭"出错词本 */
    private boolean wrongResolved;
}
```

- [ ] **Step 2: 创建 StudyService（本任务先实现 answer，getCards 在 Task 7 补充）**

```java
package com.example.lwx.service;

import com.example.lwx.dto.AnswerRequest;
import com.example.lwx.dto.AnswerResponse;
import com.example.lwx.entity.AnswerRecord;
import com.example.lwx.entity.ProgressStatus;
import com.example.lwx.entity.StudyMode;
import com.example.lwx.entity.UserProfile;
import com.example.lwx.entity.WordProgress;
import com.example.lwx.entity.WrongBook;
import com.example.lwx.exception.NotFoundException;
import com.example.lwx.repository.AnswerRecordRepository;
import com.example.lwx.repository.UserProfileRepository;
import com.example.lwx.repository.WordProgressRepository;
import com.example.lwx.repository.WordRepository;
import com.example.lwx.repository.WrongBookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class StudyService {

    public static final Long DEFAULT_USER_ID = 1L;
    private static final int MASTER_CORRECT_COUNT = 5;
    private static final int MASTER_STREAK = 3;
    private static final int WRONG_RESOLVE_STREAK = 3;

    private final WordRepository wordRepository;
    private final WordProgressRepository progressRepository;
    private final AnswerRecordRepository answerRecordRepository;
    private final WrongBookRepository wrongBookRepository;
    private final UserProfileRepository userProfileRepository;

    @Transactional
    public AnswerResponse answer(AnswerRequest request) {
        wordRepository.findById(request.getWordId())
                .orElseThrow(() -> new NotFoundException("单词不存在"));

        LocalDateTime now = LocalDateTime.now();
        // 1. 答题流水
        AnswerRecord record = new AnswerRecord();
        record.setWordId(request.getWordId());
        record.setUserId(DEFAULT_USER_ID);
        record.setMode(request.getMode());
        record.setCorrect(request.getCorrect());
        record.setAnsweredAt(now);
        answerRecordRepository.save(record);

        // 2. 掌握度
        WordProgress progress = progressRepository
                .findByWordIdAndUserId(request.getWordId(), DEFAULT_USER_ID)
                .orElseGet(() -> {
                    WordProgress p = new WordProgress();
                    p.setWordId(request.getWordId());
                    p.setUserId(DEFAULT_USER_ID);
                    return p;
                });
        if (request.getCorrect()) {
            progress.setCorrectCount(progress.getCorrectCount() + 1);
            progress.setStreakCorrect(progress.getStreakCorrect() + 1);
        } else {
            progress.setWrongCount(progress.getWrongCount() + 1);
            progress.setStreakCorrect(0);
        }
        if (progress.getCorrectCount() >= MASTER_CORRECT_COUNT
                && progress.getStreakCorrect() >= MASTER_STREAK) {
            progress.setStatus(ProgressStatus.MASTERED);
        } else {
            progress.setStatus(ProgressStatus.LEARNING);
        }
        progress.setLastStudyAt(now);
        progressRepository.save(progress);

        // 3. 错词本
        boolean wrongResolved = false;
        if (!request.getCorrect()) {
            WrongBook wrong = wrongBookRepository
                    .findByWordIdAndUserId(request.getWordId(), DEFAULT_USER_ID)
                    .orElseGet(() -> {
                        WrongBook w = new WrongBook();
                        w.setWordId(request.getWordId());
                        w.setUserId(DEFAULT_USER_ID);
                        return w;
                    });
            wrong.setWrongCount(wrong.getWrongCount() + 1);
            wrong.setStreakCorrect(0);
            wrong.setResolved(false);
            wrong.setLastWrongAt(now);
            wrongBookRepository.save(wrong);
        } else {
            WrongBook wrong = wrongBookRepository
                    .findByWordIdAndUserId(request.getWordId(), DEFAULT_USER_ID)
                    .orElse(null);
            if (wrong != null && !wrong.getResolved()) {
                wrong.setStreakCorrect(wrong.getStreakCorrect() + 1);
                if (wrong.getStreakCorrect() >= WRONG_RESOLVE_STREAK) {
                    wrong.setResolved(true);
                    wrongResolved = true;
                }
                wrongBookRepository.save(wrong);
            }
        }

        // 4. 星星 + 打卡
        UserProfile profile = getOrCreateProfile();
        int stars = calcStars(request.getMode(), request.getCorrect());
        profile.setTotalStars(profile.getTotalStars() + stars);
        checkin(profile);
        userProfileRepository.save(profile);

        AnswerResponse response = new AnswerResponse();
        response.setStarsEarned(stars);
        response.setTotalStars(profile.getTotalStars());
        response.setStreakDays(profile.getStreakDays());
        response.setWrongResolved(wrongResolved);
        return response;
    }

    public UserProfile getOrCreateProfile() {
        return userProfileRepository.findById(DEFAULT_USER_ID).orElseGet(() -> {
            UserProfile p = new UserProfile();
            p.setId(DEFAULT_USER_ID);
            p.setNickname("小朋友");
            return userProfileRepository.save(p);
        });
    }

    private int calcStars(StudyMode mode, boolean correct) {
        if (!correct || mode == StudyMode.CARD) {
            return 0;
        }
        return mode == StudyMode.SPELLING ? 2 : 1;
    }

    private void checkin(UserProfile profile) {
        LocalDate today = LocalDate.now();
        LocalDate last = profile.getLastCheckinDate();
        if (today.equals(last)) {
            return;
        }
        if (today.minusDays(1).equals(last)) {
            profile.setStreakDays(profile.getStreakDays() + 1);
        } else {
            profile.setStreakDays(1);
        }
        profile.setLastCheckinDate(today);
    }
}
```

- [ ] **Step 3: 编译验证**

Run: `mvn -f E:\workspace\lwx\pom.xml compile`
Expected: BUILD SUCCESS

---

### Task 6: 出题服务（QuizService）

**Files:**
- Create: `src/main/java/com/example/lwx/dto/QuizOptionVO.java`
- Create: `src/main/java/com/example/lwx/dto/QuizQuestionVO.java`
- Create: `src/main/java/com/example/lwx/service/QuizService.java`

出题规则（设计文档 §4）：
- choice：范围内随机 N 词，每词取同年级另外 3 词的中文释义做干扰项，选项乱序
- listening：同 choice 出题逻辑，选项带"英文+中文"，前端只朗读不显示题干
- spelling：中文释义 + 首字母提示 + 单词长度
- scope=wrongbook 时仅从未消灭错词出题

- [ ] **Step 1: 创建 DTO**

`QuizOptionVO.java`：

```java
package com.example.lwx.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class QuizOptionVO {
    private Long wordId;
    private String english;
    private String chinese;
}
```

`QuizQuestionVO.java`：

```java
package com.example.lwx.dto;

import lombok.Data;

import java.util.List;

@Data
public class QuizQuestionVO {
    /** 正确答案单词ID（提交答题时回传） */
    private Long wordId;
    /** choice 模式题干英文；listening 模式仅用于 TTS 朗读 */
    private String english;
    private String phonetic;
    /** spelling 模式题干中文 */
    private String chinese;
    /** spelling 提示：首字母 */
    private String firstLetter;
    /** spelling 提示：单词长度 */
    private Integer wordLength;
    /** choice/listening 的四个选项（乱序） */
    private List<QuizOptionVO> options;
}
```

- [ ] **Step 2: 创建 QuizService**

```java
package com.example.lwx.service;

import com.example.lwx.dto.QuizOptionVO;
import com.example.lwx.dto.QuizQuestionVO;
import com.example.lwx.entity.Word;
import com.example.lwx.entity.WrongBook;
import com.example.lwx.exception.BusinessException;
import com.example.lwx.exception.NotFoundException;
import com.example.lwx.repository.WordRepository;
import com.example.lwx.repository.WrongBookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class QuizService {

    private final WordRepository wordRepository;
    private final WrongBookRepository wrongBookRepository;

    /**
     * 出题。mode: choice/spelling/listening；scope=wrongbook 时忽略年级参数
     */
    public List<QuizQuestionVO> generate(String mode, String scope,
                                         Integer grade, Integer semester, Integer unit, int count) {
        List<Word> pool = new ArrayList<>(loadPool(scope, grade, semester, unit));
        if (pool.isEmpty()) {
            throw new NotFoundException("该范围内没有单词，换个范围试试吧");
        }
        Collections.shuffle(pool);
        List<Word> picked = pool.subList(0, Math.min(count, pool.size()));

        List<QuizQuestionVO> questions = new ArrayList<>();
        for (Word word : picked) {
            switch (mode) {
                case "choice":
                case "listening":
                    questions.add(buildChoiceQuestion(word));
                    break;
                case "spelling":
                    questions.add(buildSpellingQuestion(word));
                    break;
                default:
                    throw new BusinessException("不支持的模式: " + mode);
            }
        }
        return questions;
    }

    private List<Word> loadPool(String scope, Integer grade, Integer semester, Integer unit) {
        if ("wrongbook".equals(scope)) {
            List<Long> wordIds = wrongBookRepository
                    .findByUserIdAndResolvedFalse(StudyService.DEFAULT_USER_ID)
                    .stream().map(WrongBook::getWordId).collect(Collectors.toList());
            return wordRepository.findAllById(wordIds);
        }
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

    private QuizQuestionVO buildChoiceQuestion(Word word) {
        QuizQuestionVO q = new QuizQuestionVO();
        q.setWordId(word.getId());
        q.setEnglish(word.getEnglish());
        q.setPhonetic(word.getPhonetic());

        // 同年级取 3 个干扰项（排除自身，按中文过滤避免同义词撞答案）
        List<Word> sameGrade = wordRepository.findByGrade(word.getGrade()).stream()
                .filter(w -> !w.getId().equals(word.getId()))
                .filter(w -> !w.getChinese().equals(word.getChinese()))
                .collect(Collectors.toList());
        Collections.shuffle(sameGrade);
        List<QuizOptionVO> options = sameGrade.stream().limit(3)
                .map(w -> new QuizOptionVO(w.getId(), w.getEnglish(), w.getChinese()))
                .collect(Collectors.toList());
        options.add(new QuizOptionVO(word.getId(), word.getEnglish(), word.getChinese()));
        Collections.shuffle(options);
        q.setOptions(options);
        return q;
    }

    private QuizQuestionVO buildSpellingQuestion(Word word) {
        QuizQuestionVO q = new QuizQuestionVO();
        q.setWordId(word.getId());
        q.setEnglish(word.getEnglish());
        q.setChinese(word.getChinese());
        q.setFirstLetter(word.getEnglish().substring(0, 1));
        q.setWordLength(word.getEnglish().length());
        return q;
    }
}
```

- [ ] **Step 3: 编译验证**

Run: `mvn -f E:\workspace\lwx\pom.xml compile`
Expected: BUILD SUCCESS

---

### Task 7: 其余 Service 与全部 Controller

**Files:**
- Create: `src/main/java/com/example/lwx/dto/CardVO.java`
- Create: `src/main/java/com/example/lwx/dto/UnitProgressVO.java`
- Create: `src/main/java/com/example/lwx/dto/DashboardVO.java`
- Create: `src/main/java/com/example/lwx/dto/WrongWordVO.java`
- Create: `src/main/java/com/example/lwx/service/WordService.java`
- Create: `src/main/java/com/example/lwx/service/WrongBookService.java`
- Create: `src/main/java/com/example/lwx/service/DashboardService.java`
- Modify: `src/main/java/com/example/lwx/service/StudyService.java`（追加 getCards 方法）
- Create: `src/main/java/com/example/lwx/web/WordController.java`
- Create: `src/main/java/com/example/lwx/web/StudyController.java`
- Create: `src/main/java/com/example/lwx/web/QuizController.java`
- Create: `src/main/java/com/example/lwx/web/WrongBookController.java`
- Create: `src/main/java/com/example/lwx/web/DashboardController.java`

- [ ] **Step 1: 创建 DTO**

`CardVO.java`：

```java
package com.example.lwx.dto;

import lombok.Data;

@Data
public class CardVO {
    private Long wordId;
    private String english;
    private String chinese;
    private String phonetic;
    private String status;
}
```

`UnitProgressVO.java`：

```java
package com.example.lwx.dto;

import lombok.Data;

@Data
public class UnitProgressVO {
    private Integer grade;
    private Integer semester;
    private Integer unit;
    private long totalWords;
    private long masteredWords;
}
```

`DashboardVO.java`：

```java
package com.example.lwx.dto;

import lombok.Data;

import java.util.List;

@Data
public class DashboardVO {
    private int totalStars;
    private int streakDays;
    /** 今日已学（去重单词数） */
    private long todayWords;
    /** 今日正确率（0-100，无答题为 0） */
    private int todayAccuracy;
    private List<UnitProgressVO> unitProgress;
}
```

`WrongWordVO.java`：

```java
package com.example.lwx.dto;

import lombok.Data;

@Data
public class WrongWordVO {
    private Long wordId;
    private String english;
    private String chinese;
    private String phonetic;
    private int wrongCount;
    /** 距离"消灭"还差几次连对 */
    private int remainToResolve;
}
```

- [ ] **Step 2: 创建 WordService**

```java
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
```

- [ ] **Step 3: StudyService 追加 getCards 方法**（插入到 `getOrCreateProfile` 方法之前；类头部需补充 import：`com.example.lwx.dto.CardVO`、`com.example.lwx.entity.Word`、`java.util.Comparator`、`java.util.List`、`java.util.Map`、`java.util.stream.Collectors`）

```java
    /** 取单词卡组：未掌握（NEW/LEARNING）的词优先 */
    public List<CardVO> getCards(Integer grade, Integer semester, Integer unit, int count) {
        List<Word> words = wordRepository.findByGradeAndSemesterAndUnit(grade, semester, unit);
        Map<Long, WordProgress> progressMap = progressRepository.findByUserId(DEFAULT_USER_ID)
                .stream().collect(Collectors.toMap(WordProgress::getWordId, p -> p));
        // 未掌握在前，已掌握在后
        words.sort(Comparator.comparingInt(w -> {
            WordProgress p = progressMap.get(w.getId());
            return p != null && p.getStatus() == ProgressStatus.MASTERED ? 1 : 0;
        }));
        return words.stream().limit(count).map(w -> {
            CardVO vo = new CardVO();
            vo.setWordId(w.getId());
            vo.setEnglish(w.getEnglish());
            vo.setChinese(w.getChinese());
            vo.setPhonetic(w.getPhonetic());
            WordProgress p = progressMap.get(w.getId());
            vo.setStatus(p == null ? "NEW" : p.getStatus().name());
            return vo;
        }).collect(Collectors.toList());
    }
```

- [ ] **Step 4: 创建 WrongBookService**

```java
package com.example.lwx.service;

import com.example.lwx.dto.WrongWordVO;
import com.example.lwx.entity.Word;
import com.example.lwx.entity.WrongBook;
import com.example.lwx.repository.WordRepository;
import com.example.lwx.repository.WrongBookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WrongBookService {

    private static final int RESOLVE_STREAK = 3;

    private final WrongBookRepository wrongBookRepository;
    private final WordRepository wordRepository;

    public List<WrongWordVO> listUnresolved() {
        List<WrongBook> wrongs = wrongBookRepository
                .findByUserIdAndResolvedFalse(StudyService.DEFAULT_USER_ID);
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
            vo.setRemainToResolve(RESOLVE_STREAK - wb.getStreakCorrect());
            return vo;
        }).collect(Collectors.toList());
    }
}
```

- [ ] **Step 5: 创建 DashboardService**

```java
package com.example.lwx.service;

import com.example.lwx.dto.DashboardVO;
import com.example.lwx.dto.UnitProgressVO;
import com.example.lwx.entity.AnswerRecord;
import com.example.lwx.entity.ProgressStatus;
import com.example.lwx.entity.UserProfile;
import com.example.lwx.entity.Word;
import com.example.lwx.entity.WordProgress;
import com.example.lwx.repository.AnswerRecordRepository;
import com.example.lwx.repository.WordProgressRepository;
import com.example.lwx.repository.WordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final WordRepository wordRepository;
    private final WordProgressRepository progressRepository;
    private final AnswerRecordRepository answerRecordRepository;
    private final StudyService studyService;

    public DashboardVO getDashboard() {
        UserProfile profile = studyService.getOrCreateProfile();
        DashboardVO vo = new DashboardVO();
        vo.setTotalStars(profile.getTotalStars());
        vo.setStreakDays(profile.getStreakDays());

        // 今日统计
        LocalDateTime dayStart = LocalDate.now().atStartOfDay();
        List<AnswerRecord> todayRecords = answerRecordRepository
                .findByUserIdAndAnsweredAtBetween(StudyService.DEFAULT_USER_ID, dayStart, dayStart.plusDays(1));
        vo.setTodayWords(todayRecords.stream().map(AnswerRecord::getWordId).distinct().count());
        long correct = todayRecords.stream().filter(AnswerRecord::getCorrect).count();
        vo.setTodayAccuracy(todayRecords.isEmpty() ? 0 : (int) (correct * 100 / todayRecords.size()));

        // 单元进度
        Set<Long> masteredIds = progressRepository.findByUserId(StudyService.DEFAULT_USER_ID).stream()
                .filter(p -> p.getStatus() == ProgressStatus.MASTERED)
                .map(WordProgress::getWordId).collect(Collectors.toSet());
        Map<String, UnitProgressVO> unitMap = new LinkedHashMap<>();
        List<Word> allWords = wordRepository.findAll();
        allWords.sort(Comparator.comparing(Word::getGrade)
                .thenComparing(Word::getSemester).thenComparing(Word::getUnit));
        for (Word w : allWords) {
            String key = w.getGrade() + "-" + w.getSemester() + "-" + w.getUnit();
            UnitProgressVO up = unitMap.computeIfAbsent(key, k -> {
                UnitProgressVO u = new UnitProgressVO();
                u.setGrade(w.getGrade());
                u.setSemester(w.getSemester());
                u.setUnit(w.getUnit());
                return u;
            });
            up.setTotalWords(up.getTotalWords() + 1);
            if (masteredIds.contains(w.getId())) {
                up.setMasteredWords(up.getMasteredWords() + 1);
            }
        }
        vo.setUnitProgress(new ArrayList<>(unitMap.values()));
        return vo;
    }
}
```

- [ ] **Step 6: 创建 5 个 Controller**

`WordController.java`：

```java
package com.example.lwx.web;

import com.example.lwx.entity.Word;
import com.example.lwx.exception.ApiResponse;
import com.example.lwx.service.WordService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/words")
@RequiredArgsConstructor
public class WordController {

    private final WordService wordService;

    @GetMapping
    public ApiResponse<List<Word>> list(@RequestParam(required = false) Integer grade,
                                        @RequestParam(required = false) Integer semester,
                                        @RequestParam(required = false) Integer unit) {
        return ApiResponse.success(wordService.list(grade, semester, unit));
    }
}
```

`StudyController.java`：

```java
package com.example.lwx.web;

import com.example.lwx.dto.AnswerRequest;
import com.example.lwx.dto.AnswerResponse;
import com.example.lwx.dto.CardVO;
import com.example.lwx.exception.ApiResponse;
import com.example.lwx.service.StudyService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/study")
@RequiredArgsConstructor
public class StudyController {

    private final StudyService studyService;

    @GetMapping("/cards")
    public ApiResponse<List<CardVO>> cards(@RequestParam Integer grade,
                                           @RequestParam Integer semester,
                                           @RequestParam Integer unit,
                                           @RequestParam(defaultValue = "10") Integer count) {
        return ApiResponse.success(studyService.getCards(grade, semester, unit, count));
    }

    @PostMapping("/answer")
    public ApiResponse<AnswerResponse> answer(@Valid @RequestBody AnswerRequest request) {
        return ApiResponse.success(studyService.answer(request));
    }
}
```

`QuizController.java`：

```java
package com.example.lwx.web;

import com.example.lwx.dto.QuizQuestionVO;
import com.example.lwx.exception.ApiResponse;
import com.example.lwx.service.QuizService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/quiz")
@RequiredArgsConstructor
public class QuizController {

    private final QuizService quizService;

    @GetMapping
    public ApiResponse<List<QuizQuestionVO>> generate(@RequestParam String mode,
                                                      @RequestParam(required = false) String scope,
                                                      @RequestParam(required = false) Integer grade,
                                                      @RequestParam(required = false) Integer semester,
                                                      @RequestParam(required = false) Integer unit,
                                                      @RequestParam(defaultValue = "10") Integer count) {
        return ApiResponse.success(quizService.generate(mode, scope, grade, semester, unit, count));
    }
}
```

`WrongBookController.java`：

```java
package com.example.lwx.web;

import com.example.lwx.dto.WrongWordVO;
import com.example.lwx.exception.ApiResponse;
import com.example.lwx.service.WrongBookService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/wrongbook")
@RequiredArgsConstructor
public class WrongBookController {

    private final WrongBookService wrongBookService;

    @GetMapping
    public ApiResponse<List<WrongWordVO>> list() {
        return ApiResponse.success(wrongBookService.listUnresolved());
    }
}
```

`DashboardController.java`：

```java
package com.example.lwx.web;

import com.example.lwx.dto.DashboardVO;
import com.example.lwx.exception.ApiResponse;
import com.example.lwx.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping
    public ApiResponse<DashboardVO> dashboard() {
        return ApiResponse.success(dashboardService.getDashboard());
    }
}
```

- [ ] **Step 7: 编译并启动，接口冒烟**

Run: `mvn -f E:\workspace\lwx\pom.xml compile`
Expected: BUILD SUCCESS

启动后逐个验证（浏览器或 PowerShell `Invoke-RestMethod`）：
- `http://localhost:8081/api/dashboard` → code=200，totalStars=0
- `http://localhost:8081/api/words?grade=4&semester=1&unit=1` → 返回单词列表
- `http://localhost:8081/api/quiz?mode=choice&grade=4&count=5` → 每题 4 个选项
- POST `http://localhost:8081/api/study/answer`（body: `{"wordId":1,"mode":"CHOICE","correct":true}`）→ starsEarned=1

---

### Task 8: 前端公共资源与首页

**Files:**
- Create: `src/main/resources/static/css/style.css`
- Create: `src/main/resources/static/js/common.js`
- Create: `src/main/resources/static/index.html`

- [ ] **Step 1: 创建 common.js**（API 封装 + TTS + 反馈提示）

```javascript
// 通用工具：API 请求、TTS 发音、反馈提示

async function api(path, options = {}) {
  const resp = await fetch(path, {
    headers: { 'Content-Type': 'application/json' },
    ...options,
  });
  const body = await resp.json();
  if (body.code !== 200) {
    throw new Error(body.message || '出错了，再试一次吧');
  }
  return body.data;
}

// 浏览器 TTS 朗读英文
function speak(text) {
  if (!window.speechSynthesis) return;
  window.speechSynthesis.cancel();
  const utter = new SpeechSynthesisUtterance(text);
  utter.lang = 'en-US';
  utter.rate = 0.8;
  window.speechSynthesis.speak(utter);
}

// 提交答题结果，返回 {starsEarned,totalStars,streakDays,wrongResolved}
function submitAnswer(wordId, mode, correct) {
  return api('/api/study/answer', {
    method: 'POST',
    body: JSON.stringify({ wordId, mode, correct }),
  });
}

// 顶部浮动提示（答对答错通用）
function showToast(text, ok = true) {
  const el = document.createElement('div');
  el.className = 'toast ' + (ok ? 'toast-ok' : 'toast-err');
  el.textContent = text;
  document.body.appendChild(el);
  setTimeout(() => el.remove(), 1600);
}

// 从 URL 取学习范围参数
function getScopeParams() {
  const p = new URLSearchParams(location.search);
  return {
    grade: p.get('grade'),
    semester: p.get('semester'),
    unit: p.get('unit'),
    scope: p.get('scope'),
    mode: p.get('mode'),
  };
}
```

- [ ] **Step 2: 创建 style.css**（儿童友好：圆角大按钮、明快配色、大字体）

```css
* { margin: 0; padding: 0; box-sizing: border-box; }
body {
  font-family: "Comic Sans MS", "微软雅黑", sans-serif;
  background: linear-gradient(160deg, #fef6e4 0%, #d8f3ff 100%);
  min-height: 100vh;
  color: #333;
}
.container { max-width: 640px; margin: 0 auto; padding: 20px; }
.header { text-align: center; padding: 16px 0; }
.header h1 { font-size: 28px; color: #ff8c42; }
.stats-bar {
  display: flex; justify-content: space-around;
  background: #fff; border-radius: 20px; padding: 14px;
  box-shadow: 0 4px 12px rgba(0,0,0,.08); margin-bottom: 20px;
}
.stats-bar .item { text-align: center; font-size: 15px; }
.stats-bar .num { font-size: 26px; font-weight: bold; color: #ff8c42; }
.mode-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 16px; margin-bottom: 20px; }
.mode-btn {
  display: block; text-decoration: none; text-align: center; cursor: pointer;
  padding: 26px 10px; border-radius: 20px; font-size: 20px; color: #fff;
  box-shadow: 0 4px 10px rgba(0,0,0,.12); transition: transform .15s;
}
.mode-btn:active { transform: scale(.96); }
.mode-card { background: #ffb84d; }
.mode-choice { background: #6dc36d; }
.mode-spelling { background: #5aa9e6; }
.mode-listening { background: #b287d8; }
.mode-wrong { background: #ef767a; grid-column: span 2; }
.panel { background: #fff; border-radius: 20px; padding: 20px; box-shadow: 0 4px 12px rgba(0,0,0,.08); margin-bottom: 16px; }
.unit-row { display: flex; align-items: center; gap: 10px; padding: 8px 0; font-size: 15px; }
.progress-track { flex: 1; height: 12px; background: #eee; border-radius: 6px; overflow: hidden; }
.progress-fill { height: 100%; background: #6dc36d; border-radius: 6px; }
select, input[type=text] {
  font-size: 18px; padding: 10px 14px; border: 2px solid #ffd9a0;
  border-radius: 12px; outline: none; background: #fff;
}
.btn {
  display: inline-block; border: none; cursor: pointer; text-decoration: none;
  font-size: 20px; color: #fff; background: #ff8c42;
  padding: 12px 32px; border-radius: 14px; box-shadow: 0 3px 8px rgba(0,0,0,.15);
}
.btn:active { transform: scale(.96); }
.btn-green { background: #6dc36d; }
.btn-red { background: #ef767a; }
/* 单词卡 */
.card-scene { perspective: 900px; margin: 20px auto; width: 320px; height: 220px; }
.card-inner {
  width: 100%; height: 100%; position: relative;
  transform-style: preserve-3d; transition: transform .5s; cursor: pointer;
}
.card-inner.flipped { transform: rotateY(180deg); }
.card-face {
  position: absolute; inset: 0; backface-visibility: hidden;
  display: flex; flex-direction: column; justify-content: center; align-items: center;
  background: #fff; border-radius: 20px; box-shadow: 0 6px 16px rgba(0,0,0,.12);
}
.card-back { transform: rotateY(180deg); background: #fff7e8; }
.card-face .word { font-size: 34px; font-weight: bold; color: #ff8c42; }
.card-face .phonetic { font-size: 18px; color: #999; margin-top: 8px; }
.card-face .meaning { font-size: 28px; color: #333; }
/* 选择题选项 */
.option-list { display: grid; gap: 12px; margin-top: 16px; }
.option-btn {
  font-size: 19px; text-align: left; padding: 14px 18px;
  border: 2px solid #ffd9a0; border-radius: 14px; background: #fff; cursor: pointer;
}
.option-btn.right { background: #d9f2d9; border-color: #6dc36d; }
.option-btn.wrong { background: #fde2e2; border-color: #ef767a; }
/* 提示浮层 */
.toast {
  position: fixed; top: 40px; left: 50%; transform: translateX(-50%);
  padding: 12px 28px; border-radius: 30px; font-size: 20px; color: #fff;
  z-index: 99; animation: pop .2s;
}
.toast-ok { background: #6dc36d; }
.toast-err { background: #ef767a; }
@keyframes pop { from { transform: translateX(-50%) scale(.6); } }
.center { text-align: center; }
.mt16 { margin-top: 16px; }
```

- [ ] **Step 3: 创建 index.html**（统计栏 + 学习范围选择 + 模式入口 + 单元进度）

```html
<!DOCTYPE html>
<html lang="zh-CN">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>快乐背单词</title>
  <link rel="stylesheet" href="css/style.css">
</head>
<body>
<div class="container">
  <div class="header"><h1>🌟 快乐背单词 🌟</h1></div>

  <div class="stats-bar">
    <div class="item"><div class="num" id="stars">-</div>⭐ 星星</div>
    <div class="item"><div class="num" id="streak">-</div>🔥 连续打卡</div>
    <div class="item"><div class="num" id="today">-</div>📖 今日已学</div>
    <div class="item"><div class="num" id="accuracy">-</div>🎯 正确率</div>
  </div>

  <div class="panel center">
    选择范围：
    <select id="grade">
      <option value="4">四年级</option>
      <option value="5">五年级</option>
      <option value="6">六年级</option>
    </select>
    <select id="semester">
      <option value="1">上册</option>
      <option value="2">下册</option>
    </select>
    <select id="unit"></select>
  </div>

  <div class="mode-grid">
    <a class="mode-btn mode-card" id="goCard">🃏 单词卡</a>
    <a class="mode-btn mode-choice" id="goChoice">✅ 选择题</a>
    <a class="mode-btn mode-spelling" id="goSpelling">✏️ 拼写</a>
    <a class="mode-btn mode-listening" id="goListening">🎧 听音辨词</a>
    <a class="mode-btn mode-wrong" href="wrongbook.html">📕 我的错词本</a>
  </div>

  <div class="panel">
    <h3>单元进度</h3>
    <div id="unitProgress"></div>
  </div>
</div>
<script src="js/common.js"></script>
<script>
  const gradeSel = document.getElementById('grade');
  const semesterSel = document.getElementById('semester');
  const unitSel = document.getElementById('unit');
  let allUnits = [];

  function refreshUnitOptions() {
    const g = +gradeSel.value, s = +semesterSel.value;
    const units = allUnits.filter(u => u.grade === g && u.semester === s);
    unitSel.innerHTML = units.map(u => `<option value="${u.unit}">Unit ${u.unit}</option>`).join('');
  }

  function scopeQuery() {
    return `grade=${gradeSel.value}&semester=${semesterSel.value}&unit=${unitSel.value}`;
  }

  document.getElementById('goCard').onclick = () => location.href = 'study.html?' + scopeQuery();
  document.getElementById('goChoice').onclick = () => location.href = 'quiz.html?mode=choice&' + scopeQuery();
  document.getElementById('goSpelling').onclick = () => location.href = 'spelling.html?' + scopeQuery();
  document.getElementById('goListening').onclick = () => location.href = 'quiz.html?mode=listening&' + scopeQuery();
  gradeSel.onchange = semesterSel.onchange = refreshUnitOptions;

  (async () => {
    const d = await api('/api/dashboard');
    document.getElementById('stars').textContent = d.totalStars;
    document.getElementById('streak').textContent = d.streakDays;
    document.getElementById('today').textContent = d.todayWords;
    document.getElementById('accuracy').textContent = d.todayAccuracy + '%';
    allUnits = d.unitProgress;
    refreshUnitOptions();
    const gradeName = { 4: '四', 5: '五', 6: '六' };
    document.getElementById('unitProgress').innerHTML = d.unitProgress.map(u => {
      const pct = u.totalWords ? Math.round(u.masteredWords * 100 / u.totalWords) : 0;
      return `<div class="unit-row">
        <span>${gradeName[u.grade]}${u.semester === 1 ? '上' : '下'} U${u.unit}</span>
        <div class="progress-track"><div class="progress-fill" style="width:${pct}%"></div></div>
        <span>${u.masteredWords}/${u.totalWords}</span>
      </div>`;
    }).join('');
  })().catch(e => showToast(e.message, false));
</script>
</body>
</html>
```

- [ ] **Step 4: 验证**

启动应用，浏览器打开 `http://localhost:8081/`。
Expected: 统计栏显示数字、单元下拉正确联动、单元进度条渲染。

---

### Task 9: 单词卡页面与选择题/听音页面

**Files:**
- Create: `src/main/resources/static/study.html`
- Create: `src/main/resources/static/quiz.html`

- [ ] **Step 1: 创建 study.html**（卡片翻转，"认识"= CARD 答对，"不认识"= CARD 答错入错词本）

```html
<!DOCTYPE html>
<html lang="zh-CN">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>单词卡</title>
  <link rel="stylesheet" href="css/style.css">
</head>
<body>
<div class="container">
  <div class="header"><h1>🃏 单词卡</h1></div>
  <div class="panel center" id="panel">
    <div id="counter"></div>
    <div class="card-scene">
      <div class="card-inner" id="card">
        <div class="card-face">
          <div class="word" id="english"></div>
          <div class="phonetic" id="phonetic"></div>
          <button class="btn mt16" id="speakBtn">🔊 发音</button>
        </div>
        <div class="card-face card-back">
          <div class="meaning" id="chinese"></div>
        </div>
      </div>
    </div>
    <div>点击卡片翻转</div>
    <div class="mt16">
      <button class="btn btn-green" id="knowBtn">😊 认识</button>
      <button class="btn btn-red" id="unknownBtn">😵 不认识</button>
    </div>
    <div class="mt16"><a class="btn" href="index.html">🏠 回首页</a></div>
  </div>
</div>
<script src="js/common.js"></script>
<script>
  const p = getScopeParams();
  let cards = [], idx = 0;
  const cardEl = document.getElementById('card');
  cardEl.onclick = () => cardEl.classList.toggle('flipped');
  document.getElementById('speakBtn').onclick = (e) => {
    e.stopPropagation();
    speak(cards[idx].english);
  };

  function render() {
    if (idx >= cards.length) {
      document.getElementById('panel').innerHTML =
        '<h2>🎉 这组学完啦！</h2><div class="mt16"><a class="btn" href="index.html">🏠 回首页</a></div>';
      return;
    }
    const c = cards[idx];
    cardEl.classList.remove('flipped');
    document.getElementById('counter').textContent = `${idx + 1} / ${cards.length}`;
    document.getElementById('english').textContent = c.english;
    document.getElementById('phonetic').textContent = c.phonetic || '';
    document.getElementById('chinese').textContent = c.chinese;
    speak(c.english);
  }

  async function mark(correct) {
    await submitAnswer(cards[idx].wordId, 'CARD', correct);
    if (!correct) showToast('记入错词本，多练几次！', false);
    idx++;
    render();
  }
  document.getElementById('knowBtn').onclick = () => mark(true);
  document.getElementById('unknownBtn').onclick = () => mark(false);

  (async () => {
    cards = await api(`/api/study/cards?grade=${p.grade}&semester=${p.semester}&unit=${p.unit}&count=10`);
    if (!cards.length) { showToast('这个单元还没有单词', false); return; }
    render();
  })().catch(e => showToast(e.message, false));
</script>
</body>
</html>
```

- [ ] **Step 2: 创建 quiz.html**（choice 与 listening 共用；listening 隐藏题干只朗读；支持 scope=wrongbook）

```html
<!DOCTYPE html>
<html lang="zh-CN">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>答题挑战</title>
  <link rel="stylesheet" href="css/style.css">
</head>
<body>
<div class="container">
  <div class="header"><h1 id="title"></h1></div>
  <div class="panel center" id="panel">
    <div id="counter"></div>
    <div class="mt16" id="question" style="font-size:34px;color:#ff8c42;font-weight:bold"></div>
    <button class="btn mt16" id="speakBtn">🔊 再听一遍</button>
    <div class="option-list" id="options"></div>
    <div class="mt16" id="scoreLine"></div>
    <div class="mt16"><a class="btn" href="index.html">🏠 回首页</a></div>
  </div>
</div>
<script src="js/common.js"></script>
<script>
  const p = getScopeParams();
  const isListening = p.mode === 'listening';
  document.getElementById('title').textContent = isListening ? '🎧 听音辨词' : '✅ 选择题';
  let questions = [], idx = 0, gotStars = 0, locked = false;

  document.getElementById('speakBtn').onclick = () => speak(questions[idx].english);

  function render() {
    if (idx >= questions.length) {
      document.getElementById('panel').innerHTML =
        `<h2>🎉 挑战完成！共获得 ${gotStars} ⭐</h2><div class="mt16"><a class="btn" href="index.html">🏠 回首页</a></div>`;
      return;
    }
    locked = false;
    const q = questions[idx];
    document.getElementById('counter').textContent = `${idx + 1} / ${questions.length}`;
    document.getElementById('question').textContent = isListening ? '👂 听发音选答案' : q.english;
    document.getElementById('options').innerHTML = q.options.map((o, i) =>
      `<button class="option-btn" data-i="${i}">${String.fromCharCode(65 + i)}. ${isListening ? o.english + '　' + o.chinese : o.chinese}</button>`
    ).join('');
    document.querySelectorAll('.option-btn').forEach(btn => btn.onclick = () => choose(+btn.dataset.i, btn));
    speak(q.english);
  }

  async function choose(i, btn) {
    if (locked) return;
    locked = true;
    const q = questions[idx];
    const correct = q.options[i].wordId === q.wordId;
    if (correct) {
      btn.classList.add('right');
    } else {
      btn.classList.add('wrong');
      const rightIdx = q.options.findIndex(o => o.wordId === q.wordId);
      document.querySelectorAll('.option-btn')[rightIdx].classList.add('right');
      speak(q.english);
    }
    const r = await submitAnswer(q.wordId, isListening ? 'LISTENING' : 'CHOICE', correct);
    if (correct) {
      gotStars += r.starsEarned;
      showToast(`答对啦 +${r.starsEarned}⭐`, true);
      if (r.wrongResolved) showToast('太棒了，消灭一个错词！', true);
    } else {
      showToast(`正确答案：${q.options.find(o => o.wordId === q.wordId).chinese}`, false);
    }
    document.getElementById('scoreLine').textContent = `本轮已获得 ${gotStars} ⭐`;
    setTimeout(() => { idx++; render(); }, 1400);
  }

  (async () => {
    let url = `/api/quiz?mode=${isListening ? 'listening' : 'choice'}&count=10`;
    url += p.scope === 'wrongbook' ? '&scope=wrongbook'
        : `&grade=${p.grade}&semester=${p.semester}&unit=${p.unit}`;
    questions = await api(url);
    render();
  })().catch(e => showToast(e.message, false));
</script>
</body>
</html>
```

- [ ] **Step 3: 验证**

从首页进入单词卡、选择题、听音辨词三个流程各完成一轮。
Expected: 卡片可翻转、发音正常；选择题即时判分变色；答对星星数累加；答错朗读并提示正确答案。

---

### Task 10: 拼写页面与错词本页面

**Files:**
- Create: `src/main/resources/static/spelling.html`
- Create: `src/main/resources/static/wrongbook.html`

- [ ] **Step 1: 创建 spelling.html**

```html
<!DOCTYPE html>
<html lang="zh-CN">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>拼写练习</title>
  <link rel="stylesheet" href="css/style.css">
</head>
<body>
<div class="container">
  <div class="header"><h1>✏️ 拼写练习</h1></div>
  <div class="panel center" id="panel">
    <div id="counter"></div>
    <div class="mt16" style="font-size:28px" id="chinese"></div>
    <div class="mt16" style="font-size:20px;color:#999" id="hint"></div>
    <div class="mt16">
      <input type="text" id="input" autocomplete="off" placeholder="输入英文单词，回车提交">
    </div>
    <div class="mt16">
      <button class="btn btn-green" id="submitBtn">提交</button>
    </div>
    <div class="mt16" id="scoreLine"></div>
    <div class="mt16"><a class="btn" href="index.html">🏠 回首页</a></div>
  </div>
</div>
<script src="js/common.js"></script>
<script>
  const p = getScopeParams();
  let questions = [], idx = 0, gotStars = 0, locked = false;
  const input = document.getElementById('input');

  function render() {
    if (idx >= questions.length) {
      document.getElementById('panel').innerHTML =
        `<h2>🎉 挑战完成！共获得 ${gotStars} ⭐</h2><div class="mt16"><a class="btn" href="index.html">🏠 回首页</a></div>`;
      return;
    }
    locked = false;
    const q = questions[idx];
    document.getElementById('counter').textContent = `${idx + 1} / ${questions.length}`;
    document.getElementById('chinese').textContent = q.chinese;
    document.getElementById('hint').textContent =
      `提示：${q.firstLetter}${'_'.repeat(q.wordLength - 1)}（${q.wordLength} 个字母）`;
    input.value = '';
    input.focus();
  }

  async function submit() {
    if (locked || !input.value.trim()) return;
    locked = true;
    const q = questions[idx];
    const correct = input.value.trim().toLowerCase() === q.english.toLowerCase();
    const r = await submitAnswer(q.wordId, 'SPELLING', correct);
    if (correct) {
      gotStars += r.starsEarned;
      showToast(`拼对啦 +${r.starsEarned}⭐`, true);
      if (r.wrongResolved) showToast('太棒了，消灭一个错词！', true);
    } else {
      showToast(`正确拼写：${q.english}`, false);
      speak(q.english);
    }
    document.getElementById('scoreLine').textContent = `本轮已获得 ${gotStars} ⭐`;
    setTimeout(() => { idx++; render(); }, 1400);
  }
  document.getElementById('submitBtn').onclick = submit;
  input.addEventListener('keydown', e => { if (e.key === 'Enter') submit(); });

  (async () => {
    questions = await api(`/api/quiz?mode=spelling&grade=${p.grade}&semester=${p.semester}&unit=${p.unit}&count=10`);
    render();
  })().catch(e => showToast(e.message, false));
</script>
</body>
</html>
```

- [ ] **Step 2: 创建 wrongbook.html**

```html
<!DOCTYPE html>
<html lang="zh-CN">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>错词本</title>
  <link rel="stylesheet" href="css/style.css">
</head>
<body>
<div class="container">
  <div class="header"><h1>📕 我的错词本</h1></div>
  <div class="panel">
    <div id="list"></div>
    <div class="center mt16">
      <a class="btn btn-red" id="battleBtn" href="quiz.html?mode=choice&scope=wrongbook">🔥 错词大作战</a>
      <a class="btn" href="index.html">🏠 回首页</a>
    </div>
  </div>
</div>
<script src="js/common.js"></script>
<script>
  (async () => {
    const words = await api('/api/wrongbook');
    const listEl = document.getElementById('list');
    if (!words.length) {
      listEl.innerHTML = '<div class="center" style="font-size:22px">🎉 太棒了，一个错词都没有！</div>';
      document.getElementById('battleBtn').style.display = 'none';
      return;
    }
    listEl.innerHTML = words.map(w => `
      <div class="unit-row" style="font-size:18px">
        <span style="min-width:110px;font-weight:bold;color:#ff8c42;cursor:pointer"
              onclick="speak('${w.english}')">🔊 ${w.english}</span>
        <span style="flex:1">${w.chinese}</span>
        <span style="color:#ef767a">错 ${w.wrongCount} 次</span>
        <span style="color:#6dc36d">还差 ${w.remainToResolve} 次连对</span>
      </div>`).join('');
  })().catch(e => showToast(e.message, false));
</script>
</body>
</html>
```

- [ ] **Step 3: 最终手工验收（对照设计文档 §10）**

Run: `mvn -f E:\workspace\lwx\pom.xml clean package` → BUILD SUCCESS，然后启动应用逐项验证：

1. 首次启动词库自动导入，重启日志显示跳过导入
2. 首页：统计栏、范围选择联动、单元进度条正常
3. 单词卡：翻转、发音、"不认识"入错词本
4. 选择题/听音辨词：判分、变色、星星累加、答错朗读
5. 拼写：首字母提示、判分、答对 +2⭐
6. 错词本：列表显示错误次数；错词大作战连对 3 次后该词从列表消失
7. 打卡：答题后首页"连续打卡"≥1
8. 首页统计与实际行为一致（今日已学、正确率）
