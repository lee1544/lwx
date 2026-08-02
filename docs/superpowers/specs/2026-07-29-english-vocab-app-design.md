# 小学英语背单词应用（lwx）设计文档

日期：2026-07-29
状态：已确认（方案 A：精简单体版）

## 1. 背景与目标

为即将升入五年级的小学生做一个网页版英语背单词应用。内置人教版 PEP 四、五、六年级教材常见词汇，支持单词卡、选择题、拼写、听音辨词四种学习模式，通过星星积分、错词本、连续打卡保持学习兴趣。

约束与决策：

- 单用户、免登录（表结构预留 `user_id` 字段，默认值 1，便于未来扩展多用户）
- 前后端一体：Spring Boot 后端 + `resources/static` 静态页面
- 框架配置沿用 content_review_platform（CRP）风格；不引入 Security/JWT/OSS/Tika/易盾/DeepSeek
- AI 例句生成（DeepSeek）作为二期功能，本期仅在表结构预留 `example` 字段

## 2. 技术栈与项目结构

- Spring Boot 2.6.13（dependencyManagement 导入 spring-boot-dependencies，与 CRP 一致）
- Java 8（与 CRP 保持一致）
- spring-boot-starter-web / data-jpa / validation
- Druid 1.2.20 连接池 + mysql-connector-j 8.0.33
- Lombok（provided）、Gson 2.8.9
- 构建插件：maven-compiler-plugin + spring-boot-maven-plugin（repackage，mainClass 指向 `com.example.lwx.LwxApplication`）

```
lwx/
├── src/main/java/com/example/lwx/
│   ├── LwxApplication.java          # 启动类
│   ├── config/                      # CorsConfig、WordDataInitializer（词库种子导入）
│   ├── web/                         # WordController、StudyController、QuizController、
│   │                                #   WrongBookController、DashboardController
│   ├── service/                     # WordService、StudyService、QuizService、
│   │                                #   WrongBookService、DashboardService
│   ├── repository/                  # 各实体 JPA Repository
│   ├── entity/                      # Word、WordProgress、AnswerRecord、WrongBook、UserProfile
│   ├── dto/                         # 请求/响应对象（QuizQuestionVO、DashboardVO、AnswerRequest 等）
│   └── exception/                   # ApiResponse、BusinessException、NotFoundException、
│                                    #   GlobalExceptionHandler（照搬 CRP 风格）
├── src/main/resources/
│   ├── static/                      # index/study/quiz/spelling/wrongbook 五个页面
│   ├── data/                        # words_grade4.json、words_grade5.json、words_grade6.json
│   ├── application.properties       # 环境变量注入风格（${DB_URL:} 等）
│   ├── application-dev.properties
│   └── application-prod.properties  # 放 resources 根目录，加入 .gitignore，禁止放 static/
└── pom.xml
```

注：现有 `src/main/java/com/example/Main.java` 为脚手架残留，初始化时删除。

## 3. 数据模型

数据库：MySQL，库名 `lwx`；dev 环境 `spring.jpa.hibernate.ddl-auto=update` 自动建表。

### word（词库）

| 字段 | 类型 | 说明 |
|---|---|---|
| id | BIGINT PK | 自增 |
| grade | INT | 年级：4/5/6 |
| semester | INT | 学期：1=上册，2=下册 |
| unit | INT | 单元号 |
| english | VARCHAR(64) | 英文单词 |
| chinese | VARCHAR(128) | 中文释义 |
| phonetic | VARCHAR(64) | 音标（可空） |
| example | VARCHAR(255) | 例句（预留，可空） |
| created_at | DATETIME | 创建时间 |

### word_progress（单词掌握度）

| 字段 | 说明 |
|---|---|
| id / word_id / user_id(默认1) | 唯一约束 (word_id, user_id) |
| status | NEW / LEARNING / MASTERED |
| correct_count / wrong_count | 累计对错次数 |
| last_study_at | 最近学习时间 |

状态流转：首次作答 NEW→LEARNING；累计答对 ≥5 且最近连续 3 次答对 →MASTERED；MASTERED 后答错回退 LEARNING。

### answer_record（答题流水）

id、word_id、user_id、mode（CARD/CHOICE/SPELLING/LISTENING）、correct（bool）、answered_at。供统计"今日已学"、正确率。

### wrong_book（错词本）

id、word_id、user_id、wrong_count、streak_correct（连续答对次数）、resolved（bool）、last_wrong_at。任何模式答错即入本（已存在则 wrong_count+1、streak_correct 清零、resolved 置 false）；此后该词连续答对 3 次自动 resolved=true（"消灭"）。

### user_profile（用户档案）

id=1、nickname、total_stars、streak_days、last_checkin_date。应用启动时若不存在则初始化一条。

## 4. 业务规则

- 星星：CARD 模式标记"认识"不给星；CHOICE/LISTENING 答对 +1⭐；SPELLING 答对 +2⭐；答错不扣星
- 打卡：当天首次提交答题（POST /api/study/answer）即打卡；`last_checkin_date` 为昨天则 streak_days+1，更早则重置为 1，当天已打卡则不变
- 出题（QuizService）：
  - choice：在指定范围随机取 N 词，每词从同年级其他词随机取 3 个中文释义做干扰项，选项乱序
  - listening：同 choice 出题逻辑，但前端不显示题干单词，只用 `speechSynthesis` 朗读英文；四个选项均显示“英文 + 中文释义”
  - spelling：返回中文释义 + 首字母提示 + 单词长度
- 出题范围 scope：按 grade/semester/unit 过滤，或 `wrongbook`（仅未消灭错词）

## 5. API 设计

统一 `ApiResponse<T>` 包装（code/message/data），异常经 GlobalExceptionHandler 转换，风格同 CRP。

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | /api/words?grade=&semester=&unit= | 按条件过滤返回单词列表（词库浏览） |
| GET | /api/study/cards?grade=&semester=&unit=&count= | 取单词卡组（优先未掌握词） |
| GET | /api/quiz?mode=choice\|spelling\|listening&grade=&semester=&unit=&scope=&count=10 | 服务端出题 |
| POST | /api/study/answer | 提交答题 {wordId, mode, correct}；更新进度/错词本/星星/打卡，返回本次得星与最新总星数 |
| GET | /api/wrongbook | 未消灭错词列表 |
| GET | /api/dashboard | 总星星、连续打卡、今日已学词数、今日正确率、各单元掌握进度（首页单元下拉与进度条均由此接口提供） |

## 6. 前端页面（原生 HTML + CSS + JS，fetch 调用 API）

- `index.html`：星星数、打卡天数、单元进度条、四个模式大按钮入口；卡通明快配色、大字体大按钮，适合小学生
- `study.html`：单词卡翻转（正面英文+音标+发音按钮，背面中文），标记"认识/不认识"（不认识按答错计入错词本）
- `quiz.html`：选择题与听音辨词共用（mode 参数区分）；即时判分，答对星星动画，答错红色提示正确答案并朗读
- `spelling.html`：中文+首字母提示，输入框拼写，回车判分
- `wrongbook.html`：错词列表（含错误次数），一键发起错词专项练习（跳转 quiz.html?scope=wrongbook）

发音统一封装 `speak(text)` 工具函数，使用浏览器 `speechSynthesis`（en-US），无外部依赖。

## 7. 词库种子数据

- `resources/data/words_grade{4,5,6}.json`，按 PEP 教材上下册、单元分组整理，合计约 500 词，含英文、中文、音标
- `WordDataInitializer`（CommandLineRunner）：启动时 `word` 表为空则解析 JSON 批量导入，非空则跳过（幂等）

## 8. 配置管理

- `application.properties`：`spring.datasource.url=${DB_URL:}`、`${DB_USERNAME:}`、`${DB_PASSWORD:}` 环境变量注入风格，Druid 连接池参数沿用 CRP
- `application-dev.properties`：本地 MySQL 默认值、`ddl-auto=update`、显示 SQL
- `application-prod.properties`：放 `src/main/resources/` 根目录并加入 `.gitignore`；通过 `-Dspring.profiles.active=prod` 激活；严禁放入 static/ 等可被 HTTP 访问的目录

## 9. 错误处理

- 参数校验（validation 注解）失败 → 400，友好中文提示
- 词库范围内无单词、wordId 不存在 → NotFoundException → 404
- 统一兜底 → 500，日志记录，前端展示"出错了，再试一次吧"

## 10. 测试计划

本期不写单元测试（用户决定），以手工验收为准：

- 应用启动后词库自动导入，重启不重复导入
- 四个页面完整流程：单词卡翻转/标记、选择题、拼写、听音辨词（TTS 发音正常）
- 答对加星、答错入错词本、连续答对 3 次消灭错词
- 打卡连续天数在连续/中断场景下正确变化
- 首页统计数据与实际学习行为一致

## 11. 未来扩展（本期不做）

- 多用户账号（user_id 已预留）
- DeepSeek 生成例句与记忆提示（example 字段已预留）
- 艾宾浩斯记忆曲线复习计划
