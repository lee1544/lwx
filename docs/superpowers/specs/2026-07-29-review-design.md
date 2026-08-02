# 防遗忘复习 设计文档

日期：2026-07-29
状态：已获用户批准
前置：单词闯关"完成即掌握"语义（完成一组即全部 MASTERED）；单元进度 = MASTERED / 单元总词数

## 目标

已掌握（MASTERED）的单词按遗忘曲线定期重考，防止"点亮后永远不再考"导致遗忘。
原则：单元进度只涨不掉，保护孩子成就感；无到期词时零打扰。

## 复习规则（核心状态机）

- `word_progress` 新增字段：
  - `review_round`（Integer，默认 0）：已通过的复习轮次 0~4
  - `next_review_date`（LocalDate，可空）：下次复习到期日，null = 无需复习
- 间隔序列：第 3 / 7 / 15 / 30 天，共 4 轮
- 单词被标记 MASTERED 时（`DailyTaskService.markMastered` 与 `StudyService` 日常达标两条路径）：
  `reviewRound=0`，`nextReviewDate=今天+3`
- 复习答对（首次作答）：`newRound = round + 1`；`newRound >= 4` → `nextReviewDate=null` 永久掌握；否则 `nextReviewDate = 今天 + [3,7,15,30][newRound]`（即通过第 1 轮后隔 7 天、第 2 轮后隔 15 天、第 3 轮后隔 30 天，第 4 轮通过即毕业）
- 复习答错（首次作答）：`round=0`，`nextReviewDate=今天+3`；词进错词本（复用现有 submitAnswer 逻辑）；**status 保持 MASTERED，单元进度不回退**
- 配套修改：`StudyService.answer()` 现状是答错清零连对后会把 MASTERED 词降级回 LEARNING（单元进度会掉）；本期改为 **MASTERED 状态一旦达成不再降级**（无论普通练习还是复习答错），与"进度只涨不掉"原则一致

## 存量数据

- 已有 MASTERED 但 `next_review_date` 为 null 且 `review_round=0` 的词：首次调用 `GET /api/review/today` 时批量初始化 `nextReviewDate=今天+3`
- 每日复习上限 15 个：按 `next_review_date` 升序取前 15，其余顺延，自然分批

## 后端

- `WordProgress` 实体加 2 字段（ddl-auto=update 自动建列）
- `WordProgressRepository` 新增派生查询：
  - `findByUserIdAndStatusAndNextReviewDateLessThanEqual(userId, MASTERED, today)`
  - `findByUserIdAndStatusAndNextReviewDateIsNull(userId, MASTERED)`（存量初始化用：ddl-auto 给旧行补的 review_round 为 null，代码里仅对 null 行补今天+3；已毕业 round=4 的 null 行保持不动）
- 新建 `ReviewService`：
  - `today()`：先做存量初始化，再查到期词、按到期日排序、截前 15、联 Word 表出 `ReviewVO {count, words[{wordId, word, meaning, phonetic}]}`（count 为截断后数量）
  - `answer(wordId, correct)`：按状态机更新 round 和 nextReviewDate
- 新建 `ReviewController`：
  - `GET /api/review/today` → ReviewVO
  - `POST /api/review/answer` body `{wordId, correct}` → 返回成功即可
- 星星与错词本不新写：前端沿用 `submitAnswer(wordId, mode, correct)`（走 /api/study/answer，答对 +1 星、答错自动进错词本）

## 前端

- 新页 `review.html`：复用 daily.html 小测形态
  - 每词随机一种题型：中选英 / 英选中 / 听音辨词 / 拼写
  - 答错回队尾重做直到全对；仅首次作答提交 `submitAnswer` + `/api/review/answer`
  - 全部完成出成绩页：答对 X/N + 鼓励语；错过的词提示"已加入错词本，3 天后再考"
  - 无到期词直接访问时显示空态"今天没有要复习的词"
- `index.html`：单词闯关横幅下方新增复习横幅
  - `🔔 今日复习 N 个词`，点击进 review.html
  - `GET /api/review/today` 的 count=0 时整条隐藏（默认 display:none，有数据才显示）

## 不做的事（YAGNI）

- 不做复习日历/复习历史页
- 不做复习提醒推送
- 复习会话不设全对 bonus 星星（每词答对 +1 已够）
- 数学模块不参与本期复习机制

## 验收

1. `mvn -o compile` 通过且字节码 52；重启后 `GET /api/review/today` 返回存量词初始化后的列表（首日 count=0，因 nextReviewDate=今天+3）
2. 手工把某词 `next_review_date` 改为今天 → 首页出现复习横幅、review.html 可完整走完一轮，答对后 round+1、日期后移
3. 复习答错：round 归 0、3 天后到期、错词本出现该词、单元进度仍 100%
4. 4 轮全过的词 `next_review_date=null`，不再出现在复习队列
