package com.example.lwx.service;

import com.example.lwx.dto.MathProblemVO;
import com.example.lwx.entity.MathProblemType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 数学口算出题引擎：按题型 + 难度(1-3)随机生成 {题面, 答案}。
 * 全部用 BigDecimal 精确计算，除法按"先定商再反推被除数"构造，保证结果无无限小数。
 */
@Component
public class MathProblemGenerator {

    public MathProblemVO generate(MathProblemType type, int level) {
        MathProblemVO vo;
        if (level <= 0) {
            // 幼小衔接启蒙：10 以内加减，强制整数题
            vo = integer(0);
        } else {
            switch (type) {
                case DECIMAL:
                    vo = decimal(level);
                    break;
                case INTEGER:
                    vo = integer(level);
                    break;
                case SMART:
                    vo = smart(level);
                    break;
                default:
                    vo = integer(level);
                    break;
            }
        }
        vo.setType((level <= 0 ? MathProblemType.INTEGER : type).name());
        vo.setLevel(level);
        return vo;
    }

    /* ---------- 小数乘除 ---------- */

    private MathProblemVO decimal(int level) {
        ThreadLocalRandom r = ThreadLocalRandom.current();
        boolean mul = r.nextBoolean();
        if (level <= 1) {
            if (mul) {
                // 一位小数 × 一位整数，如 0.3 × 4
                BigDecimal a = BigDecimal.valueOf(r.nextInt(2, 100), 1);
                int b = r.nextInt(2, 10);
                return vo(fmt(a) + " × " + b, a.multiply(BigDecimal.valueOf(b)));
            }
            // 商为一位小数、除数为一位整数，反推被除数，如 2.4 ÷ 3
            BigDecimal q = BigDecimal.valueOf(r.nextInt(2, 100), 1);
            int d = r.nextInt(2, 10);
            return vo(fmt(q.multiply(BigDecimal.valueOf(d))) + " ÷ " + d, q);
        }
        if (level == 2) {
            if (mul) {
                if (r.nextBoolean()) {
                    // 两位小数 × 一位整数，如 0.25 × 4
                    BigDecimal a = BigDecimal.valueOf(r.nextInt(5, 100), 2);
                    int b = r.nextInt(2, 10);
                    return vo(fmt(a) + " × " + b, a.multiply(BigDecimal.valueOf(b)));
                }
                // 一位小数 × 一位小数，如 1.2 × 0.3
                BigDecimal a = BigDecimal.valueOf(r.nextInt(11, 100), 1);
                BigDecimal b = BigDecimal.valueOf(r.nextInt(2, 10), 1);
                return vo(fmt(a) + " × " + fmt(b), a.multiply(b));
            }
            // 除数为一位小数，如 3.6 ÷ 0.4
            BigDecimal q = BigDecimal.valueOf(r.nextInt(2, 30));
            BigDecimal d = BigDecimal.valueOf(r.nextInt(2, 10), 1);
            return vo(fmt(q.multiply(d)) + " ÷ " + fmt(d), q);
        }
        // 3 档：乘除混合两步，先构造整除的除法再乘整数，如 2.4 ÷ 3 × 5
        BigDecimal q = BigDecimal.valueOf(r.nextInt(2, 50), 1);
        int d = r.nextInt(2, 10);
        int e = r.nextInt(2, 10);
        return vo(fmt(q.multiply(BigDecimal.valueOf(d))) + " ÷ " + d + " × " + e,
                q.multiply(BigDecimal.valueOf(e)));
    }

    /* ---------- 整数四则 ---------- */

    private MathProblemVO integer(int level) {
        ThreadLocalRandom r = ThreadLocalRandom.current();
        if (level <= 0) {
            // 幼小衔接启蒙：10 以内加减法，结果非负
            if (r.nextBoolean()) {
                int a = r.nextInt(1, 10), b = r.nextInt(1, 11 - a);
                return vo(a + " + " + b, BigDecimal.valueOf(a + b));
            }
            int a = r.nextInt(2, 10), b = r.nextInt(1, a);
            return vo(a + " - " + b, BigDecimal.valueOf(a - b));
        }
        if (level <= 1) {
            switch (r.nextInt(4)) {
                case 0: {
                    int a = r.nextInt(10, 100), b = r.nextInt(10, 100);
                    return vo(a + " + " + b, BigDecimal.valueOf(a + b));
                }
                case 1: {
                    int a = r.nextInt(10, 100), b = r.nextInt(10, 100);
                    return vo(Math.max(a, b) + " - " + Math.min(a, b), BigDecimal.valueOf(Math.abs(a - b)));
                }
                case 2: {
                    int a = r.nextInt(2, 10), b = r.nextInt(2, 10);
                    return vo(a + " × " + b, BigDecimal.valueOf((long) a * b));
                }
                default: {
                    int q = r.nextInt(2, 10), d = r.nextInt(2, 10);
                    return vo((q * d) + " ÷ " + d, BigDecimal.valueOf(q));
                }
            }
        }
        if (level == 2) {
            // 两步混合：a ± b×c，先乘除后加减
            int b = r.nextInt(2, 10), c = r.nextInt(2, 10), bc = b * c;
            if (r.nextBoolean()) {
                int a = r.nextInt(10, 100);
                return vo(a + " + " + b + " × " + c, BigDecimal.valueOf(a + bc));
            }
            int a = r.nextInt(bc, bc + 90);
            return vo(a + " - " + b + " × " + c, BigDecimal.valueOf(a - bc));
        }
        // 3 档：带括号或双乘积
        if (r.nextBoolean()) {
            int a = r.nextInt(11, 60), b = r.nextInt(11, 60), c = r.nextInt(2, 10);
            return vo("(" + a + " + " + b + ") × " + c, BigDecimal.valueOf((long) (a + b) * c));
        }
        int a = r.nextInt(6, 16), b = r.nextInt(6, 16), c = r.nextInt(2, 10), d = r.nextInt(2, 10);
        int left = a * b, right = c * d;
        String p;
        if (left >= right) {
            p = a + " × " + b + " - " + c + " × " + d;
            return vo(p, BigDecimal.valueOf(left - right));
        }
        p = c + " × " + d + " - " + a + " × " + b;
        return vo(p, BigDecimal.valueOf(right - left));
    }

    /* ---------- 凑整巧算 ---------- */

    private MathProblemVO smart(int level) {
        ThreadLocalRandom r = ThreadLocalRandom.current();
        int hi = level <= 1 ? 10 : level == 2 ? 40 : 100;
        switch (r.nextInt(6)) {
            case 0: {
                int n = r.nextInt(3, hi);
                return vo("25 × " + n + " × 4", BigDecimal.valueOf(100L * n));
            }
            case 1: {
                int n = r.nextInt(2, Math.max(3, hi / 3));
                return vo("125 × " + n + " × 8", BigDecimal.valueOf(1000L * n));
            }
            case 2: {
                int n = r.nextInt(3, hi);
                return vo("99 × " + n + " + " + n, BigDecimal.valueOf(100L * n));
            }
            case 3: {
                int n = r.nextInt(3, hi);
                return vo("101 × " + n + " - " + n, BigDecimal.valueOf(100L * n));
            }
            case 4: {
                int n = r.nextInt(3, hi);
                return vo(n + " × 5 × 2", BigDecimal.valueOf(10L * n));
            }
            default: {
                // 接近整百的加法凑整，如 456 + 199
                int a = r.nextInt(100, 900);
                int b = r.nextBoolean() ? 199 : 299;
                return vo(a + " + " + b, BigDecimal.valueOf(a + b));
            }
        }
    }

    /* ---------- 工具 ---------- */

    private MathProblemVO vo(String problem, BigDecimal answer) {
        MathProblemVO v = new MathProblemVO();
        v.setProblem(problem);
        v.setAnswer(fmt(answer));
        return v;
    }

    /** 去掉多余尾零：2.40 → 2.4、100.0 → 100、0.50 → 0.5 */
    static String fmt(BigDecimal v) {
        BigDecimal s = v.stripTrailingZeros();
        return (s.scale() < 0 ? s.setScale(0) : s).toPlainString();
    }
}
