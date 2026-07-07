package com.example.demo.repository;

import com.example.demo.entity.StudyPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

/**
 * ============================================================
 * 备考计划数据访问层（Repository）
 * ============================================================
 *
 * 【什么是 JpaRepository？】
 * Spring Data JPA 提供的接口，继承后自动获得 CRUD 方法：
 *   save(entity)       — 新增或更新（有 ID 则更新，无 ID 则新增）
 *   findById(id)       — 按主键查询
 *   findAll()          — 查询全部
 *   deleteById(id)     — 按主键删除
 *   count()            — 统计总数
 *   全部无需手写 SQL，Spring Data JPA 在运行时自动生成实现类
 *
 * 【自定义查询方法】
 * Spring Data JPA 支持"方法命名约定"自动生成查询：
 *   方法名按特定规则拼接 → 框架自动解析为 JPQL/SQL
 *   例如：
 *     findTopByUserIdOrderByCreatedAtDesc(uid)
 *       → SELECT * FROM study_plan WHERE user_id = ? ORDER BY created_at DESC LIMIT 1
 *
 * 【命名规则详解】
 *   find       → 查询操作
 *   Top        → 只取第一条（LIMIT 1）— 类似的关键字还有 First、TopN
 *   ByUserId   → WHERE user_id = ?  — "By" 后跟实体字段名（驼峰转下划线）
 *   OrderByCreatedAtDesc → ORDER BY created_at DESC  — Desc 降序 / Asc 升序
 *
 *   可选值：Optional<StudyPlan> 而非直接返回 StudyPlan
 *   好处：调用方可以安全地处理"查不到数据"的情况
 *     Optional.ofNullable(null) → .orElse(defaultValue) / .orElseThrow()
 *
 * 【泛型参数】
 *   JpaRepository<StudyPlan, Long>
 *     StudyPlan — 实体类型（操作的数据库表）
 *     Long      — 主键类型（对应 StudyPlan.id 的类型）
 *
 * 【Spring 如何管理 Repository】
 *   Spring 启动时会扫描所有继承 JpaRepository 的接口
 *   → 通过 JDK 动态代理生成实现类的代理对象
 *   → 注入到需要它们的 Service 中（通过构造器注入）
 */
public interface StudyPlanRepository extends JpaRepository<StudyPlan, Long> {

    /**
     * 查询指定用户最近创建的一条备考计划
     *
     * SQL 等价：SELECT * FROM study_plan
     *           WHERE user_id = ?
     *           ORDER BY created_at DESC
     *           LIMIT 1
     *
     * 使用场景：
     *   - 用户登录后自动加载最新的备考计划
     *   - 多轮对话时默认关联最新计划
     *
     * 【Optional】 — 用户可能还没有生成过计划，返回 Optional.empty()
     *   调用方：findTopByUserId...(uid).orElse(null)
     *
     * 【Top】— 等价于 SQL 的 LIMIT 1
     *   Spring Data JPA 还支持：
     *     findFirstBy...    — 同 Top
     *     findTop3By...    — 取前 3 条
     */
    Optional<StudyPlan> findTopByUserIdOrderByCreatedAtDesc(Long userId);

    /**
     * 查询指定用户的所有备考计划，按创建时间倒序
     *
     * SQL 等价：SELECT * FROM study_plan
     *           WHERE user_id = ?
     *           ORDER BY created_at DESC
     *
     * 使用场景：
     *   - 用户的"历史计划"列表页
     *   - 对比不同参数生成的不同计划
     *
     * 返回 List<StudyPlan>，如果没有记录则返回空列表（非 null）
     */
    List<StudyPlan> findByUserIdOrderByCreatedAtDesc(Long userId);
}
