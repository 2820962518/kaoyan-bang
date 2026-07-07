package com.example.demo.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

/**
 * ============================================================
 * 生成备考计划的请求 DTO（Data Transfer Object）
 * ============================================================
 *
 * 【什么是 DTO？】
 * DTO 是专门用于接收前端请求参数的对象，和数据库实体（Entity）分开。
 * 这样做的好处：
 *   1. 职责分离 — Entity 负责数据库映射，DTO 负责参数校验和传输
 *   2. 安全性   — 前端不能随意设置 Entity 的所有字段（如 id、userId）
 *   3. 灵活性   — DTO 可以和 Entity 的字段不完全一致
 *
 * 【数据流】
 *   前端 JSON → Spring MVC 反序列化为 StudyPlanRequest
 *   → @Valid 触发校验 → Controller 提取参数 → Service 处理
 *
 * 【校验注解说明】
 *   所有校验注解来自 jakarta.validation.constraints 包
 *   由 Spring Boot 自动引入的 Hibernate Validator 实现
 *   当校验失败时，Spring MVC 会自动返回 400 Bad Request
 *   并在响应体中包含 message 中定义的错误提示
 *   前端可以捕获这些错误并展示给用户
 *
 * 【@Data】 — Lombok 自动生成：
 *   - 所有字段的 getter 方法（如 getDaysUntilExam()）
 *   - 所有字段的 setter 方法（如 setDaysUntilExam(Integer)）
 *   - toString()、equals()、hashCode()
 *   省去手写样板代码
 */
@Data
public class StudyPlanRequest {

    /**
     * 距离考试的天数
     *
     * 【@NotNull】  — 字段不能为 null（必须有值传来）
     * 【@Min(1)】   — 最小值为 1 天（今天考试也得提前 1 天规划）
     * 【@Max(730)】 — 最大值为 730 天（约 2 年，更长的计划没有实际意义）
     *
     * 使用 Integer 而非 int 的原因：
     *   - Integer 可以为 null，配合 @NotNull 能区分"没传"和"传了 0"
     *   - 如果用 int，没传值时默认为 0，校验逻辑会出问题
     *
     * 【message 参数】 — 校验失败时返回给前端的提示文字
     *   用户看到这些文字后能知道如何修正输入
     */
    @NotNull(message = "距考试天数不能为空")
    @Min(value = 1, message = "距考试天数至少为1天")
    @Max(value = 730, message = "距考试天数最多为730天")
    private Integer daysUntilExam;

    /**
     * 薄弱科目，逗号分隔的字符串
     *
     * 【@NotBlank】 — 和 @NotNull 的区别：
     *   @NotNull  — 不能为 null（null 才报错，空字符串 "" 不报错）
     *   @NotEmpty — 不能为 null 且不能为空字符串/空集合
     *   @NotBlank — 不能为 null、不能为空字符串、不能为纯空格
     *   这里用 @NotBlank 最严格，确保 AI 收到了有效的科目信息
     *
     * 示例值："英语,数学,政治"
     * 前端表单中的 placeholder 会提示用户用逗号分隔
     */
    @NotBlank(message = "薄弱科目不能为空")
    private String weakSubjects;

    /**
     * 每日可用学习时间（单位：小时）
     *
     * 使用 Double 类型支持小数，如 2.5 表示 2 小时 30 分钟
     *
     * 【@Min(1)】  — 至少 1 小时，少于 1 小时无法做有效规划
     * 【@Max(16)】 — 最多 16 小时，考虑到吃饭睡觉通勤等必要时间
     *
     * Double 类型的校验和 Integer 略有不同：
     *   - @Min/@Max 对 Double 也有效，内部调用 doubleValue()
     *   - 但精度比较用的是 BigDecimal，避免浮点误差
     */
    @NotNull(message = "每日学习时间不能为空")
    @Min(value = 1, message = "每日学习时间至少1小时")
    @Max(value = 16, message = "每日学习时间最多16小时")
    private Double dailyHours;

    /**
     * 目标总分（可选）
     *
     * 没有加 @NotNull/@Min 等校验注解，因为：
     *   1. 不是所有考试都有"总分"概念（如雅思是 1-9 分制）
     *   2. 有些用户可能还没有明确的目标分数
     *   3. AI 可以在没有目标分数的情况下生成通用计划
     *
     * 在 Service 层会判断：if (req.getTargetScore() != null) 再拼入 Prompt
     */
    private Integer targetScore;

    /**
     * 考试类型（可选）
     *
     * 前端是一个下拉选择框，预设了常见的考试类型：
     *   考研、公务员、雅思、托福、四六级、教资、司法考试、CPA
     *
     * 没有用 @NotBlank 约束，因为：
     *   - Service 层有默认值处理（null 时默认为 "考研"）
     *   - 给用户方便，非必填也能生成计划
     *
     * AI 收到此参数后会针对考试特点定制：
     *   - 考研 → 强调四门科目平衡、政治时政热点
     *   - 雅思 → 强调听说读写、推荐剑桥真题
     *   - CPA  → 强调做题量、推荐网课
     */
    private String examType;
}
