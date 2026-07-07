package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

/**
 * ============================================================
 * 备考计划实体类 — 对应数据库表 study_plan
 * ============================================================
 *
 * 【作用】
 * 存储用户每次生成的备考计划，包括：
 *   - 用户输入的备考参数（距考天数、薄弱科目、每日时间等）
 *   - AI 大模型生成的完整备考计划内容（Markdown 格式）
 *   - 生成时间戳，用于追溯历史
 *
 * 【设计要点】
 *   1. 每次点"重新生成"会创建一条新记录，而非覆盖旧记录
 *      这样用户可以对比不同参数下 AI 给出的不同方案
 *   2. planContent 使用 LONGTEXT 类型，因为 AI 输出的 Markdown
 *      内容很长（可达数千字，包含表格、多级标题等）
 *   3. paramsDigest 存储生成时的参数 JSON 摘要，方便未来做
 *      "参数没变就不用重新生成"的缓存判断
 *   4. weakSubjects 用逗号分隔字符串存储（如 "英语,数学,政治"），
 *      简单直接，无需额外建关联表
 *
 * 【@Entity】 — 告诉 Spring Data JPA 这是一个数据库实体
 *   Spring Boot 启动时 JPA 会自动扫描此注解，在 MySQL 中创建
 *   对应的 study_plan 表（依赖于 application.properties 中的
 *   spring.jpa.hibernate.ddl-auto=update 配置）
 *
 * 【@Table(name = "study_plan")】 — 指定数据库表名
 *   如果不写，JPA 会默认用类名小写 → 表名 "study_plan" 相同，
 *   但显式写上更清晰，避免命名歧义
 *
 * 【Lombok 注解】
 *   @Data          — 自动生成 getter/setter/toString/equals/hashCode
 *   @NoArgsConstructor — 生成无参构造器（JPA 规范要求）
 *   @AllArgsConstructor — 生成全参构造器（方便测试和批量赋值）
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "study_plan")
public class StudyPlan {

    // ======================== 主键 ========================

    /**
     * 主键 ID，数据库自增
     *
     * 【@Id】 — 标记为主键字段
     * 【@GeneratedValue(strategy = GenerationType.IDENTITY)】
     *   — 使用 MySQL 的 AUTO_INCREMENT 自增策略
     *   每次插入新记录时，MySQL 自动分配一个递增的 ID 值
     *   应用程序不需要手动设置此字段
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ======================== 用户标识 ========================

    /**
     * 所属用户的 ID，关联 sys_user 表
     *
     * 【nullable = false】 — 数据库列不允许为空
     *   每个计划必须属于一个已登录用户
     *
     * 注意：这里没有用 @ManyToOne 外键关联，是因为：
     *   1. 简化查询，减少 JPA 关联加载的复杂性
     *   2. 用户信息在前端 localStorage 中已有，无需每次连表查
     *   3. 微服务场景下用户表可能不在同一个数据库
     */
    @Column(nullable = false)
    private Long userId;

    // ======================== 用户输入的备考参数 ========================

    /**
     * 距离考试的天数
     *
     * 取值范围：1 ~ 730（由 DTO 层的 @Min/@Max 校验保证）
     * 这是 AI 做时间规划最核心的依据——
     *   - 不同天数对应不同的三阶段划分比例
     *   - 例如 30 天：基础 30% / 强化 40% / 冲刺 30%
     *   - 例如 365 天：基础 40% / 强化 35% / 冲刺 25%
     */
    @Column(nullable = false)
    private Integer daysUntilExam;

    /**
     * 薄弱科目，逗号分隔的字符串
     *
     * 例如："英语,数学,政治"
     * 排在前面的表示越薄弱，AI 会据此分配更多时间
     *
     * 【length = 500】 — 数据库列最大长度 500 字符
     *   足够存储 10+ 个科目名称
     *
     * 为什么不用 JSON 数组存储？
     *   - 逗号分隔更简单直观，在 SQL 中可以直接 LIKE 查询
     *   - 前端拆分也容易：weakSubjects.split(',')
     *   - 不需要引入 JSON 解析开销
     */
    @Column(nullable = false, length = 500)
    private String weakSubjects;

    /**
     * 每日可用学习时间（单位：小时）
     *
     * 使用 Double 类型支持 0.5 小时的精度
     * 例如：2.5 表示每天 2 小时 30 分钟
     *
     * AI 生成的时间分配表会对这个值做严格校验：
     *   各科目时间之和 ≤ dailyHours
     */
    @Column(nullable = false)
    private Double dailyHours;

    /**
     * 目标总分（可选字段）
     *
     * 不是所有考试都有统一的总分概念，所以设为可空
     * 如果用户填写了，AI 会在计划中体现冲刺目标的策略
     */
    private Integer targetScore;

    /**
     * 考试类型/名称（可选字段）
     *
     * 例如："考研"、"公务员考试"、"雅思"、"CPA"
     * AI 会根据不同考试的特点给出差异化建议——
     *   - 考研：强调政治+英语+数学+专业课四门平衡
     *   - 雅思：强调听说读写四项技能，推荐真题资源
     *   - CPA：强调做题量，推荐网课和题库
     *
     * 【length = 100】 — 最多 100 个字符
     */
    @Column(length = 100)
    private String examType;

    // ======================== AI 生成的内容 ========================

    /**
     * AI 大模型生成的完整备考计划（Markdown 格式）
     *
     * 【columnDefinition = "LONGTEXT"】
     *   — 使用 MySQL 的 LONGTEXT 类型（最大 4GB）
     *   因为 AI 输出的 Markdown 内容可能非常长：
     *   - 包含多个表格（每日时间分配表、周计划表等）
     *   - 包含详细的科目备考建议
     *   - 包含心态调整建议和自检清单
     *   预估每次输出 2000-5000 字
     *
     * 这个字段是整个功能的核心产出——
     *   前端读取后通过 Markdown 渲染函数转成 HTML 显示
     */
    @Column(nullable = false, columnDefinition = "LONGTEXT")
    private String planContent;

    /**
     * 生成参数摘要（JSON 格式字符串）
     *
     * 将用户输入的关键参数序列化为 JSON 存储
     * 例如：{"days":180,"subjects":"英语,数学","hours":6.0,"score":400,"examType":"考研"}
     *
     * 作用：
     *   1. 快速判断用户是否修改了参数（对比新旧摘要）
     *   2. 未来可实现"参数未变则直接返回缓存的计划"的优化
     *   3. 在计划列表页可以展示每个计划对应的参数
     *
     * 【length = 500】 — JSON 字符串不会太长
     */
    @Column(length = 500)
    private String paramsDigest;

    // ======================== 时间戳 ========================

    /**
     * 记录创建时间
     *
     * 【updatable = false】 — 一旦创建，不允许通过 JPA 更新此字段
     *   保证创建时间的不可篡改性
     *
     * 实际赋值在 @PrePersist 的 onCreate() 方法中完成
     */
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * 记录最后更新时间
     *
     * 每次调用 planRepository.save() 时
     * @PreUpdate 注解的 onUpdate() 方法会自动刷新此字段
     */
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    // ======================== JPA 生命周期回调 ========================

    /**
     * 【@PrePersist】 — JPA 生命周期回调
     *
     * 在 EntityManager 执行 persist()（即 INSERT）之前自动调用
     * 作用：自动设置 createdAt 和 updatedAt 为当前时间
     *
     * 执行时机：
     *   planRepository.save(plan) → JPA 检测到 plan.id 为 null
     *   → 判定为新增 → 触发 @PrePersist → 执行 onCreate()
     *   → 生成 INSERT SQL → 写入数据库
     */
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    /**
     * 【@PreUpdate】 — JPA 生命周期回调
     *
     * 在 EntityManager 执行 merge()（即 UPDATE）之前自动调用
     * 作用：自动刷新 updatedAt 为当前时间
     *
     * 执行时机：
     *   planRepository.save(plan) → JPA 检测到 plan.id 不为 null
     *   → 判定为更新 → 触发 @PreUpdate → 执行 onUpdate()
     *   → 生成 UPDATE SQL → 写入数据库
     */
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
