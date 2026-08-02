# 数学模块三期 · 家长答题报告 设计文档

## 背景与目标

数学口算模块一期（练习/错题本/星星）、二期（口算闯关/限时挑战/首页统计）已上线。三期只做**家长答题报告**：给家长一个只读页面，看出孩子的**薄弱题型**和**最易错的题**，据此有针对性地辅导。

范围经与用户确认后收敛为两块内容，其余候选（正确率趋势、学习坚持、闯关进度、简易方程、应用题）本期不做（YAGNI）。

## 范围（本期只做）

1. **各题型强弱对比**：小数乘除 / 整数四则 / 凑整巧算 三题型的**累计正确率**对比。
2. **易错题 TOP**：按历史错误次数降序的前 10 道题。

明确不做：正确率趋势图、学习坚持统计、闯关进度、简易方程、应用题、任何家长验证门（入口直接进）。

## 架构

纯只读功能，不新建数据表，全部从现有实体聚合：
- `MathAnswerLog`（答题流水，字段含 type/correct/userId）→ 各题型累计正确率
- `MathWrongProblem`（错题，字段含 wrongCount/resolved）→ 易错题 TOP

新增 1 个后端接口 `GET /api/math/report` + 1 个前端页面 `math-report.html` + 数学首页 1 个入口。

遵循项目约定：Java 8；不写单元测试；实体/仓储/服务/控制器沿用现有风格；静态资源改后 Copy-Item 到 `target/classes/static` 热生效；新增 Java 类需用户手动重启应用后加载。

## 后端设计

### DTO：`MathReportVO`（新建，dto 包）
```
class MathReportVO {
    List<TypeStat> byType;    // 固定 3 条，顺序 DECIMAL, INTEGER, SMART
    List<TopWrong> topWrong;  // 0~10 条

    class TypeStat {
        String type;      // 枚举名，如 "DECIMAL"
        String typeName;  // 中文，如 "小数乘除"
        long total;       // 该题型累计作答数
        long correct;     // 累计答对数
        int accuracy;     // 0-100；total=0 时为 0
    }
    class TopWrong {
        String problem;   // 题面
        String answer;    // 正确答案
        String typeName;  // 中文题型
        int wrongCount;   // 历史错误次数
        boolean resolved; // 是否已订正
    }
}
```
中文题型标签映射：`DECIMAL=小数乘除`、`INTEGER=整数四则`、`SMART=凑整巧算`。

### 仓储新增（方法名派生查询，与现有风格一致）
- `MathAnswerLogRepository`：
  - `long countByUserIdAndType(Long userId, MathProblemType type)`
  - `long countByUserIdAndTypeAndCorrectTrue(Long userId, MathProblemType type)`
- `MathWrongProblemRepository`：
  - `List<MathWrongProblem> findTop10ByUserIdOrderByWrongCountDesc(Long userId)`

### Service：`MathService.report()`
```
public MathReportVO report() {
    // byType：遍历 MathProblemType.values()（DECIMAL, INTEGER, SMART）
    //   total = countByUserIdAndType；correct = countByUserIdAndTypeAndCorrectTrue
    //   accuracy = total==0 ? 0 : (int)(correct*100/total)
    //   typeName 走中文映射
    // topWrong：findTop10ByUserIdOrderByWrongCountDesc → 映射为 TopWrong
    // 返回 MathReportVO
}
```
用户固定 `DEFAULT_USER_ID = 1L`。

### Controller：`MathController`
```
@GetMapping("/report")
public ApiResponse<MathReportVO> report() {
    return ApiResponse.success(mathService.report());
}
```

## 前端设计

### `math-report.html`（新建，static 根目录）
- 顶部标题「📊 家长报告」+ 返回按钮（回 `math.html`）。
- 页面加载 `api('/api/math/report')` 一次，渲染两个区块。
- **区块一 各题型强弱**：3 条横向进度条卡片，每条显示 `题型名 + 正确率% + （题量 N 题）`。
  - 配色：正确率 ≥85 绿 / 60–84 橙 / <60 红。
  - 最低正确率的题型（且 total>0）追加「需加强」标注。
  - 某题型 total=0：进度条置灰，右侧显示「暂无」，不参与"需加强"评选。
- **区块二 易错题 TOP**：列表，每行 `题面 = 答案`（等号高亮答案）+ `错 N 次`；`resolved=true` 的行加「✓ 已订正」小标签并弱化底色。
- **空态**：`byType` 全部 total=0 且 `topWrong` 为空时，显示「还没有作答记录，先去做几道题吧～」。
- 复用 `js/common.js` 的 `api()`；样式复用并扩展 `css/style.css`（报告专用类如 `.report-bar`/`.report-bar-fill`/`.report-wrong-item` 等）。
- 家长向页面，不需要 speak/celebrate 等儿童化动效。

### `math.html` 入口
- 在页面底部（错题本卡片之后）加一个**低调**的「📊 家长报告」入口，样式区别于给孩子的彩色大按钮，做成细长文字卡片/链接（新类如 `.report-entry`），`href="math-report.html"`。

## 数据口径说明
- 各题型正确率为**累计**（全部历史），不是近 N 天。
- 易错题 TOP **包含已订正**的题（用标签区分），因为"易错"是历史统计维度，家长仍需了解。
- 无"学习时长"数据（系统未记录时长字段），本期不展示时长类指标。

## 验收要点（浏览器手机视图 390x844）
1. `math.html` 底部出现「📊 家长报告」入口，点击进入报告页。
2. 报告页三题型进度条正确率/题量与实际流水一致，弱项标「需加强」，无数据题型显示「暂无」。
3. 易错题 TOP 按错误次数降序，已订正题带标签。
4. 全新无数据场景显示空态文案。
