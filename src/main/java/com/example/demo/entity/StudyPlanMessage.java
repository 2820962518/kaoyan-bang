package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

/**
 * ============================================================
 * 备考计划对话消息实体 — 对应数据库表 study_plan_message
 * ============================================================
 *
 * 【作用】
 * 存储备考计划的多轮对话记录，每条记录代表一轮问答中的
 * 一条消息（用户提问 或 AI 回答）。
 *
 * 【数据关系】
 *   study_plan (1) ────── (N) study_plan_message
 *   一个备考计划 包含     多条对话消息
 *   通过 planId 字段关联，不建立数据库外键约束
 *
 * 【多轮对话场景示例】
 *   用户：生成了考研180天备考计划（planId=1）
 *     ↓
 *   消息1: role="assistant", content="[完整的AI生成计划]"
 *     ↓
 *   用户提问："英语基础很差，能多安排点时间吗？"
 *   消息2: role="user", content="英语基础很差，能多安排点时间吗？"
 *     ↓
 *   AI回答："根据你的情况，建议把英语从1.5小时增加到2.5小时..."
 *   消息3: role="assistant", content="根据你的情况..."
 *     ↓
 *   用户追问："那数学会不会受影响？"
 *   消息4: role="user", content="那数学会不会受影响？"
 *     ↓
 *   ... 以此类推，所有消息按 created_at 升序排列
 *
 * 【为什么不用外键？】
 *   1. 简化代码，避免级联删除等复杂配置
 *   2. 对话消息属于日志性质的数据，不需要强一致性
 *   3. 查询时只需 WHERE plan_id = ? ORDER BY created_at ASC
 *
 * 【role 字段说明】
 *   "user"      — 用户发送的消息
 *   "assistant" — AI 大模型返回的消息
 *   这个命名遵循 OpenAI/DeepSeek 的 Chat Completions API 规范
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "study_plan_message")
public class StudyPlanMessage {

    /**
     * 主键 ID，数据库自增
     *
     * 每条消息都有一个全局唯一的 ID
     * 前端用此 ID 做消息列表的 v-for key
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 所属备考计划的 ID
     *
     * 一个计划下的所有消息共享相同的 planId
     * 查询某计划的所有对话：
     *   SELECT * FROM study_plan_message WHERE plan_id = ? ORDER BY created_at ASC
     *
     * 【nullable = false】 — 每条消息必须关联到一个计划
     */
    @Column(nullable = false)
    private Long planId;

    /**
     * 消息角色
     *
     * 取值：
     *   "user"      — 用户发送的提问
     *   "assistant" — AI 大模型的回复
     *
     * 【length = 20】 — "user" 和 "assistant" 都不超过 10 个字符
     *   长度设为 20 足够，也给未来可能的新角色留了空间
     *   （如 "system" 用于系统提示词的归档存储）
     *
     * 为什么不用 ENUM 类型？
     *   - MySQL ENUM 扩展麻烦（加新值需要 ALTER TABLE）
     *   - VARCHAR 更通用，迁移到其他数据库更容易
     *   - JPA 对 ENUM 的处理在不同版本间有差异
     */
    @Column(nullable = false, length = 20)
    private String role;

    /**
     * 消息内容
     *
     * 用户消息：通常是简短的文本问题，几十到几百字
     * AI 消息：可能是很长的 Markdown 回复（计划内容可达数千字）
     *          也可能是简短的回答（答疑场景）
     *
     * 【columnDefinition = "TEXT"】
     *   — MySQL TEXT 类型，最大 64KB
     *   对于计划生成的第一条 assistant 消息，完整的计划内容
     *   已经存储在 study_plan.plan_content 中
     *   这里的消息对话通常不会超过 TEXT 的 64KB 限制
     */
    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    /**
     * 消息创建时间
     *
     * 【updatable = false】 — 消息一旦发送，不允许修改
     *   保证对话记录的真实性和不可篡改性
     *
     * 对话按此字段升序排列，保证消息的时间顺序
     */
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * 【@PrePersist】 — 新增记录前自动设置创建时间
     *
     * 不需要 @PreUpdate，因为消息记录不允许修改
     */
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
