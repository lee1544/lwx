# 家长答题报告 实现计划

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 新增只读的家长报告页：三题型累计正确率对比 + 易错题 TOP10，入口在数学首页底部。

**Architecture:** 不新建表。后端 1 个聚合接口 `GET /api/math/report`（从 `math_answer_log` 按题型 count、从 `math_wrong_problem` 取错误次数 TOP10），前端 1 个静态页 `math-report.html` 渲染两个区块。

**Tech Stack:** Spring Boot 2.6.13 + Java 8 + JPA（方法名派生查询）+ 原生 JS/CSS。**项目约定：不写单元测试**，验收 = `mvn -o compile` + API 实测 + 浏览器手机视图截图；新增 Java 类需用户手动重启应用；静态资源 Copy-Item 到 target 热生效；不主动 git commit。

**Spec:** `docs/superpowers/specs/2026-07-29-math-parent-report-design.md`

---

### Task 1: 后端 DTO `MathReportVO`

**Files:**
- Create: `src/main/java/com/example/lwx/dto/MathReportVO.java`

- [ ] **Step 1: 创建 VO（含两个静态内嵌类，风格对齐 MathChallengeVO）**

```java
package com.example.lwx.dto;

import lombok.Data;

import java.util.List;

/** 家长报告：题型强弱 + 易错题 TOP */
@Data
public class MathReportVO {
    /** 固定 3 条，顺序 DECIMAL, INTEGER, SMART */
    private List<TypeStat> byType;
    /** 按错误次数降序，最多 10 条 */
    private List<TopWrong> topWrong;

    @Data
    public static class TypeStat {
        private String type;
        private String typeName;
        private long total;
        private long correct;
        /** 0-100，total=0 时为 0 */
        private int accuracy;
    }

    @Data
    public static class TopWrong {
        private String problem;
        private String answer;
        private String typeName;
        private int wrongCount;
        private boolean resolved;
    }
}
```

---

### Task 2: 仓储新增派生查询

**Files:**
- Modify: `src/main/java/com/example/lwx/repository/MathAnswerLogRepository.java`
- Modify: `src/main/java/com/example/lwx/repository/MathWrongProblemRepository.java`

- [ ] **Step 1: MathAnswerLogRepository 加 2 个 count 方法**

在接口体内（现有 `countByUserIdAndCorrectTrue` 之后）追加，并补 `MathProblemType` import：

```java
import com.example.lwx.entity.MathProblemType;
```

```java
    long countByUserIdAndType(Long userId, MathProblemType type);
    long countByUserIdAndTypeAndCorrectTrue(Long userId, MathProblemType type);
```

- [ ] **Step 2: MathWrongProblemRepository 加 TOP10 方法**

在现有 `findByUserIdAndResolvedFalse` 之后追加：

```java
    List<MathWrongProblem> findTop10ByUserIdOrderByWrongCountDesc(Long userId);
```

---

### Task 3: `MathService.report()` 聚合

**Files:**
- Modify: `src/main/java/com/example/lwx/service/MathService.java`

- [ ] **Step 1: 补 import**

```java
import com.example.lwx.dto.MathReportVO;
```

- [ ] **Step 2: 在 `wrongBook()` 方法之后加 report() 与题型中文映射**

```java
    /** 家长报告：三题型累计正确率 + 易错题 TOP10 */
    public MathReportVO report() {
        MathReportVO vo = new MathReportVO();

        List<MathReportVO.TypeStat> byType = new ArrayList<>();
        for (MathProblemType type : MathProblemType.values()) {
            MathReportVO.TypeStat stat = new MathReportVO.TypeStat();
            stat.setType(type.name());
            stat.setTypeName(typeName(type));
            long total = answerLogRepository.countByUserIdAndType(DEFAULT_USER_ID, type);
            long correct = answerLogRepository.countByUserIdAndTypeAndCorrectTrue(DEFAULT_USER_ID, type);
            stat.setTotal(total);
            stat.setCorrect(correct);
            stat.setAccuracy(total == 0 ? 0 : (int) (correct * 100 / total));
            byType.add(stat);
        }
        vo.setByType(byType);

        List<MathReportVO.TopWrong> topWrong = new ArrayList<>();
        for (MathWrongProblem w : wrongRepository.findTop10ByUserIdOrderByWrongCountDesc(DEFAULT_USER_ID)) {
            MathReportVO.TopWrong item = new MathReportVO.TopWrong();
            item.setProblem(w.getProblem());
            item.setAnswer(w.getAnswer());
            item.setTypeName(typeName(w.getType()));
            item.setWrongCount(w.getWrongCount() == null ? 0 : w.getWrongCount());
            item.setResolved(Boolean.TRUE.equals(w.getResolved()));
            topWrong.add(item);
        }
        vo.setTopWrong(topWrong);
        return vo;
    }

    private String typeName(MathProblemType type) {
        switch (type) {
            case DECIMAL: return "小数乘除";
            case INTEGER: return "整数四则";
            default: return "凑整巧算";
        }
    }
```

（`ArrayList`/`List`/`MathProblemType`/`MathWrongProblem` 已有 import，无需新增。）

---

### Task 4: `MathController` 加 /report 接口 + 编译

**Files:**
- Modify: `src/main/java/com/example/lwx/web/MathController.java`

- [ ] **Step 1: 补 import**

```java
import com.example.lwx.dto.MathReportVO;
```

- [ ] **Step 2: 在 `wrongbook()` 之后、`/* ---------- 口算闯关 ---------- */` 之前加接口**

```java
    /** 家长报告：题型强弱 + 易错题 TOP */
    @GetMapping("/report")
    public ApiResponse<MathReportVO> report() {
        return ApiResponse.success(mathService.report());
    }
```

- [ ] **Step 3: 编译验证**

Run: `cd E:\workspace\lwx; mvn -o -q compile`
Expected: 退出码 0，无编译错误（项目约定不写单元测试）。

---

### Task 5: style.css 报告页样式

**Files:**
- Modify: `src/main/resources/static/css/style.css`（文件末尾追加）

- [ ] **Step 1: 追加报告专用样式（配色阈值：≥85 绿 / 60-84 橙 / <60 红）**

```css
/* ===== 家长报告 ===== */
.report-entry {
  display: block; text-align: center; margin: 14px auto 0; padding: 10px 18px;
  max-width: 320px; border-radius: 14px; font-size: 15px; font-weight: 700;
  color: var(--ink-soft); background: rgba(255,255,255,.7); border: 1.5px dashed #d9c8a9;
}
.report-entry:hover { background: #fff; }
.report-row { margin: 14px 0; }
.report-row-head { display: flex; justify-content: space-between; align-items: baseline; font-weight: 700; }
.report-row-head small { color: var(--ink-soft); font-weight: 400; }
.report-tag-weak {
  display: inline-block; margin-left: 8px; padding: 1px 8px; border-radius: 999px;
  font-size: 12px; font-weight: 800; color: #fff; background: var(--red-deep);
}
.report-track { height: 14px; border-radius: 999px; background: #f1e6d4; overflow: hidden; margin-top: 6px; }
.report-fill { height: 100%; border-radius: 999px; transition: width .5s ease; }
.report-fill.good { background: linear-gradient(90deg, #74c69d, var(--green-deep)); }
.report-fill.mid { background: linear-gradient(90deg, #ffb703, var(--orange-deep)); }
.report-fill.bad { background: linear-gradient(90deg, #ef767a, var(--red-deep)); }
.report-fill.none { background: #ddd; }
.report-wrong-item {
  display: flex; align-items: center; gap: 10px; padding: 10px 4px;
  border-bottom: 1px dashed #ffe0b2; font-size: 16px;
}
.report-wrong-item.resolved { opacity: .55; }
.report-wrong-formula { flex: 1; font-weight: 700; }
.report-wrong-formula b { color: var(--green-deep); }
.report-wrong-count { color: var(--red-deep); font-weight: 800; font-size: 14px; white-space: nowrap; }
.report-tag-resolved {
  padding: 1px 8px; border-radius: 999px; font-size: 12px; font-weight: 700;
  color: var(--green-deep); background: rgba(82,183,136,.15); white-space: nowrap;
}
```

（注意确认 `--red-deep`/`--green-deep`/`--orange-deep`/`--ink-soft` 变量在 style.css :root 已存在——现有代码多处使用，无需新增。）

---

### Task 6: 页面 `math-report.html`

**Files:**
- Create: `src/main/resources/static/math-report.html`

- [ ] **Step 1: 创建页面（加载一次 /api/math/report，渲染两个区块；家长向页面无儿童动效）**

```html
<!DOCTYPE html>
<html lang="zh-CN">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>家长报告 - 李文馨学数学</title>
  <link rel="stylesheet" href="css/style.css">
</head>
<body>
<div class="container">
  <div class="header"><h1>📊 家长报告</h1></div>

  <div id="emptyPanel" class="panel center" style="display:none">
    <div style="font-size:48px">📭</div>
    <div style="font-size:17px;color:var(--ink-soft);margin-top:8px">还没有作答记录，先去做几道题吧～</div>
  </div>

  <div id="typePanel" class="panel" style="display:none">
    <h3>各题型强弱</h3>
    <div id="typeList"></div>
  </div>

  <div id="wrongPanel" class="panel" style="display:none">
    <h3>易错题 TOP</h3>
    <div id="wrongList"></div>
  </div>

  <div class="center mt16"><a class="btn" href="math.html">🏠 返回</a></div>
</div>
<script src="js/common.js"></script>
<script>
  function fillClass(acc, total) {
    if (!total) return 'none';
    if (acc >= 85) return 'good';
    if (acc >= 60) return 'mid';
    return 'bad';
  }

  (async () => {
    const r = await api('/api/math/report');
    const hasData = r.byType.some(t => t.total > 0) || r.topWrong.length > 0;
    if (!hasData) {
      document.getElementById('emptyPanel').style.display = '';
      return;
    }

    // 区块一：各题型强弱（total>0 中正确率最低的标「需加强」）
    const done = r.byType.filter(t => t.total > 0);
    const weakest = done.length > 1 ? done.reduce((a, b) => b.accuracy < a.accuracy ? b : a) : null;
    document.getElementById('typeList').innerHTML = r.byType.map(t => `
      <div class="report-row">
        <div class="report-row-head">
          <span>${t.typeName}${weakest && t.type === weakest.type ? '<span class="report-tag-weak">需加强</span>' : ''}</span>
          <span>${t.total ? t.accuracy + '%' : '暂无'} <small>${t.total ? '（' + t.total + ' 题）' : ''}</small></span>
        </div>
        <div class="report-track"><div class="report-fill ${fillClass(t.accuracy, t.total)}" style="width:${t.total ? Math.max(t.accuracy, 3) : 0}%"></div></div>
      </div>`).join('');
    document.getElementById('typePanel').style.display = '';

    // 区块二：易错题 TOP
    document.getElementById('wrongList').innerHTML = r.topWrong.length ? r.topWrong.map(w => `
      <div class="report-wrong-item${w.resolved ? ' resolved' : ''}">
        <span class="report-wrong-formula">${w.problem} = <b>${w.answer}</b> <small style="color:var(--ink-soft);font-weight:400">${w.typeName}</small></span>
        <span class="report-wrong-count">错 ${w.wrongCount} 次</span>
        ${w.resolved ? '<span class="report-tag-resolved">✓ 已订正</span>' : ''}
      </div>`).join('')
      : '<div style="color:var(--ink-soft);padding:8px 0">还没有错题，太棒了！</div>';
    document.getElementById('wrongPanel').style.display = '';
  })().catch(e => showToast(e.message, false));
</script>
</body>
</html>
```

---

### Task 7: math.html 底部加入口

**Files:**
- Modify: `src/main/resources/static/math.html`

- [ ] **Step 1: 在「累计正确率」panel 与「回首页」之间插入入口**

把

```html
  <div class="center mt16"><a class="btn" href="index.html">🏠 回首页</a></div>
```

改为

```html
  <a class="report-entry" href="math-report.html">📊 家长报告：题型强弱 · 易错题 TOP</a>

  <div class="center mt16"><a class="btn" href="index.html">🏠 回首页</a></div>
```

---

### Task 8: 同步 target + 重启 + 端到端验收

- [ ] **Step 1: 静态资源同步 target（热生效）**

Run（PowerShell，分号分隔）:
```powershell
Copy-Item E:\workspace\lwx\src\main\resources\static\math-report.html E:\workspace\lwx\target\classes\static\ -Force; Copy-Item E:\workspace\lwx\src\main\resources\static\math.html E:\workspace\lwx\target\classes\static\ -Force; Copy-Item E:\workspace\lwx\src\main\resources\static\css\style.css E:\workspace\lwx\target\classes\static\css\ -Force; Write-Output 'static-synced'
```
Expected: `static-synced`

- [ ] **Step 2: 请用户重启应用**（新增 MathReportVO/仓储方法/Service 方法/Controller 接口，需重启加载；含上一轮 DailyTaskService「完成即掌握」修复一并生效）

- [ ] **Step 3: API 验证**

Run: `Invoke-RestMethod http://localhost:8081/api/math/report` → data.byType 3 条（含中文 typeName、accuracy），data.topWrong 按 wrongCount 降序。

- [ ] **Step 4: 浏览器验收（手机视图 390x844）**
  - math.html 底部出现「📊 家长报告」虚线入口，点击可进
  - 报告页：三题型进度条配色/百分比/题量正确，最弱项带「需加强」，无作答题型显示「暂无」置灰
  - 易错题列表按次数降序，已订正带「✓ 已订正」且弱化
  - 截图确认后 Remove-Item 清理临时截图
