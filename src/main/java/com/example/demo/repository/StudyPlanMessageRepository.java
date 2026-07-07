package com.example.demo.repository;

import com.example.demo.entity.StudyPlanMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

/**
 * ============================================================
 * 备考计划对话消息数据访问层（Repository）
 * ============================================================
 *
 * 【继承说明】
 * 同样继承 JpaRepository<StudyPlanMessage, Long>，获得基础 CRUD
 *
 * 【为什么这个 Repository 只有一个自定义方法？】
 * 对话消息的查询需求非常简单：
 *   1. 按计划 ID 查所有消息（本接口的方法）
 *   2. 新增消息（JpaRepository 自带的 save）
 * 消息不需要修改和删除（保持对话记录的完整性），所以不需要额外方法
 *
 * 【扩展空间】
 * 未来如果需要更多查询能力，可以在此接口添加方法：
 *   - 查某个用户的最近 N 条对话（关联 StudyPlan 表）
 *   - 按时间范围筛选消息
 *   - 删除某个计划的所有消息（在删除计划时级联清理）
 */
public interface StudyPlanMessageRepository extends JpaRepository<StudyPlanMessage, Long> {

    /**
     * 查询某个备考计划下的所有对话消息，按创建时间升序排列
     *
     * SQL 等价：SELECT * FROM study_plan_message
     *           WHERE plan_id = ?
     *           ORDER BY created_at ASC
     *
     * 【为什么是 ASC（升序）而不是 DESC（降序）？】
     *   多轮对话需要按时间顺序构建上下文：
     *     用户问题1 → AI 回答1 → 用户问题2 → AI 回答2 → ...
     *   按升序排列才能保证消息链的时间顺序
     *   如果降序排列，AI 看到的上下文是倒着来的，回答会混乱
     *
     * 【性能说明】
     *   需要在 study_plan_message 表的 plan_id 列上创建索引：
     *     CREATE INDEX idx_plan_id ON study_plan_message(plan_id);
     *   JPA 不会自动创建此索引（它只会根据 @Column 创建表结构）
     *   如果对话消息量大，建议手动添加索引或在 @Table 注解上配置
     *
     * 使用场景：
     *   - 前端加载对话历史展示
     *   - AI 多轮对话时构建 messages[] 上下文
     *
     * 【List vs Set】
     *   返回 List 而非 Set，因为：
     *     - List 保证顺序（数据库 ORDER BY 的结果需要保持）
     *     - Set 会丢失顺序信息
     *     - 消息之间不涉及去重需求（每条消息都是唯一的）
     */
    List<StudyPlanMessage> findByPlanIdOrderByCreatedAtAsc(Long planId);
}
