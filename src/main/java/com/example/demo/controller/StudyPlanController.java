package com.example.demo.controller;

import com.example.demo.common.Result;
import com.example.demo.dto.ChatRequest;
import com.example.demo.dto.StudyPlanRequest;
import com.example.demo.entity.StudyPlan;
import com.example.demo.entity.StudyPlanMessage;
import com.example.demo.service.StudyPlanService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * ============================================================
 * 备考计划 REST API 控制器
 * ============================================================
 *
 * 【控制器的职责】
 * 控制器是前端的"入口"，负责：
 *   1. 接收 HTTP 请求（URL 路由 + 请求参数解析）
 *   2. 参数校验（配合 DTO 上的 @Valid 注解）
 *   3. 调用 Service 层处理业务逻辑
 *   4. 将结果封装为统一的 Result 格式返回给前端
 *
 * 【控制器不应该做的事】
 *   - 不写业务逻辑（业务逻辑在 Service 层）
 *   - 不写 SQL 查询（数据访问在 Repository 层）
 *   - 不直接操作数据库
 *
 * 这种分层的好处是：每一层的职责单一，修改某一层不影响其他层
 *
 * ============================================================
 * API 接口一览
 * ============================================================
 *
 * | 方法   | 路径                     | 说明                       |
 * |--------|--------------------------|----------------------------|
 * | POST   | /api/study-plan/generate | 生成/重新生成备考计划       |
 * | GET    | /api/study-plan/latest   | 获取当前用户最新计划        |
 * | POST   | /api/study-plan/chat     | 发送对话消息（多轮对话）    |
 * | GET    | /api/study-plan/chat/history | 获取某个计划的对话历史  |
 *
 * ============================================================
 *
 * 【@RestController 注解】
 *   组合了 @Controller 和 @ResponseBody：
 *     - @Controller     → 标记为 Spring MVC 控制器
 *     - @ResponseBody   → 所有方法的返回值自动序列化为 JSON
 *   不需要在每个方法上单独写 @ResponseBody
 *
 * 【@RequestMapping("/api/study-plan")】
 *   为所有接口统一添加 URL 前缀 /api/study-plan
 *   各方法的 @PostMapping/@GetMapping 只需写子路径
 *   最终 URL = 前缀 + 子路径
 *   例如：/api/study-plan + /generate = /api/study-plan/generate
 */
@RestController
@RequestMapping("/api/study-plan")
public class StudyPlanController {

    /**
     * 备考计划服务（构造器注入）
     *
     * final 修饰保证依赖不可变
     * Spring 启动时自动注入 StudyPlanService 的单例实例
     */
    private final StudyPlanService studyPlanService;

    /**
     * 构造器注入
     *
     * @param studyPlanService Spring 自动注入的 Service 实例
     *
     * 【为什么只有一个构造器时不需要 @Autowired？】
     * Spring 4.3+ 的规则：
     *   如果类只有一个构造器，Spring 会自动使用它进行依赖注入
     *   不需要显式添加 @Autowired 注解
     *   如果有多个构造器，需要用 @Autowired 标记使用哪个
     */
    public StudyPlanController(StudyPlanService studyPlanService) {
        this.studyPlanService = studyPlanService;
    }

    // ================================================================
    // 接口 1：生成/重新生成备考计划
    // ================================================================

    /**
     * ----------------------------------------------------------
     * POST /api/study-plan/generate
     * ----------------------------------------------------------
     *
     * 【功能】
     * 接收用户填写的备考参数，调用 AI 生成完整的备考计划
     * 支持"重新生成"：参数变了就生成新计划（不覆盖旧计划）
     *
     * 【请求示例】
     *   POST /api/study-plan/generate
     *   Header: X-User-Id: 1
     *   Body: {
     *     "examType": "考研",
     *     "daysUntilExam": 180,
     *     "weakSubjects": "英语,数学",
     *     "dailyHours": 6.0,
     *     "targetScore": 400
     *   }
     *
     * 【响应示例】
     *   {
     *     "code": 200,
     *     "message": "success",
     *     "data": {
     *       "id": 1,
     *       "planContent": "## 📋 备考概览\n\n| 项目 | 详情 |\n...",
     *       "daysUntilExam": 180,
     *       "weakSubjects": "英语,数学",
     *       "dailyHours": 6.0,
     *       "targetScore": 400,
     *       "examType": "考研",
     *       "createdAt": "2026-07-07T10:30:00"
     *     }
     *   }
     *
     * 【参数说明】
     * @param userId  从 HTTP Header X-User-Id 读取用户 ID
     *                注意：这是简化做法，生产环境应从 JWT Token 中解析
     *                这里为方便前后端联调，直接从 Header 传入
     *
     * @param req     @Valid 会自动触发 DTO 上的校验注解
     *                @RequestBody 将请求 JSON 反序列化为 StudyPlanRequest 对象
     *                校验失败时 Spring 自动返回 400，不进入方法体
     *
     * 【异常处理策略】
     *   IllegalArgumentException — 业务校验异常（如"请先生成计划"）
     *     → 返回 400 + 错误消息
     *   Exception — 其他所有异常（网络、API、JSON解析等）
     *     → 返回 500 + "AI生成失败: 具体原因"
     *   分层捕获确保前端拿到有意义的中文错误提示
     */
    @PostMapping("/generate")
    public Result<?> generate(
            @RequestHeader("X-User-Id") Long userId,
            @Valid @RequestBody StudyPlanRequest req) {
        try {
            // 调用 Service 层生成计划（核心业务逻辑都在 Service 中）
            StudyPlan plan = studyPlanService.generatePlan(userId, req);

            // 将实体对象的字段提取到 Map 中返回
            // 使用 LinkedHashMap 而非 HashMap，保持字段顺序
            // 不直接返回 Entity，防止暴露不需要的字段
            Map<String, Object> data = new LinkedHashMap<>();
            data.put("id", plan.getId());
            data.put("planContent", plan.getPlanContent());        // AI 生成的完整 Markdown
            data.put("daysUntilExam", plan.getDaysUntilExam());
            data.put("weakSubjects", plan.getWeakSubjects());
            data.put("dailyHours", plan.getDailyHours());
            data.put("targetScore", plan.getTargetScore());
            data.put("examType", plan.getExamType());
            data.put("createdAt", plan.getCreatedAt());

            // Result.ok(data) → 封装为 { code:200, message:"success", data:{...} }
            return Result.ok(data);
        } catch (IllegalArgumentException e) {
            // 业务异常 — 用 400 状态码，前端可据此显示友好提示
            return Result.fail(e.getMessage());
        } catch (Exception e) {
            // 系统异常 — 用 500 状态码，包含具体错误信息方便排查
            // getMessage() 可能为 null，所以拼接默认前缀
            return Result.fail(500, "AI生成失败: " + e.getMessage());
        }
    }

    // ================================================================
    // 接口 2：获取当前用户最新的备考计划
    // ================================================================

    /**
     * ----------------------------------------------------------
     * GET /api/study-plan/latest
     * ----------------------------------------------------------
     *
     * 【功能】
     * 用户进入备考计划页面时，自动加载最近一次生成的计划
     * 如果用户从未生成过计划，返回 data=null
     *
     * 【调用时机】
     * - 页面首次加载（onMounted 生命周期钩子）
     * - 用户从其他页面切换到备考计划页面
     *
     * 【请求示例】
     *   GET /api/study-plan/latest
     *   Header: X-User-Id: 1
     *
     * 【响应示例（有记录）】
     *   { "code": 200, "message": "success", "data": { "id": 1, ... } }
     *
     * 【响应示例（无记录）】
     *   { "code": 200, "message": "success", "data": null }
     *   注意：data=null 时前端显示空状态引导页
     *
     * @param userId 从 Header 读取用户 ID
     */
    @GetMapping("/latest")
    public Result<?> getLatest(@RequestHeader("X-User-Id") Long userId) {
        StudyPlan plan = studyPlanService.getLatestPlan(userId);

        // 没有计划时返回 null，前端据此展示空状态引导
        if (plan == null) {
            return Result.ok(null);
        }

        // 有记录 — 提取字段到 Map 返回
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", plan.getId());
        data.put("planContent", plan.getPlanContent());
        data.put("daysUntilExam", plan.getDaysUntilExam());
        data.put("weakSubjects", plan.getWeakSubjects());
        data.put("dailyHours", plan.getDailyHours());
        data.put("targetScore", plan.getTargetScore());
        data.put("examType", plan.getExamType());
        data.put("createdAt", plan.getCreatedAt());
        return Result.ok(data);
    }

    // ================================================================
    // 接口 3：多轮对话（用户提问，AI 基于计划回答）
    // ================================================================

    /**
     * ----------------------------------------------------------
     * POST /api/study-plan/chat
     * ----------------------------------------------------------
     *
     * 【功能】
     * 让用户基于已生成的备考计划进行提问，AI 结合计划内容给出
     * 个性化解答。每次对话都保留完整历史，形成多轮对话。
     *
     * 【多轮对话示例流程】
     *   用户：POST /chat { "planId": 1, "message": "英语基础差怎么办？" }
     *   AI：  "根据你的计划，英语每天有1.5小时，建议这样分配..."
     *   用户：POST /chat { "planId": 1, "message": "那周末能加时间吗？" }
     *   AI：  "可以的！你周日下午有2小时复盘时间，可以调整为..."
     *   （AI 能看到历史对话，理解"那"指的是什么）
     *
     * 【请求示例】
     *   POST /api/study-plan/chat
     *   Header: X-User-Id: 1
     *   Body: {
     *     "planId": 1,
     *     "message": "英语每天1.5小时感觉不够，能调整吗？"
     *   }
     *
     * 【响应示例】
     *   {
     *     "code": 200,
     *     "data": {
     *       "id": 15,
     *       "planId": 1,
     *       "role": "assistant",
     *       "content": "根据你的计划，英语每天1.5小时...",
     *       "createdAt": "2026-07-07T11:00:00"
     *     }
     *   }
     *
     * @param userId 从 Header 读取用户 ID
     * @param req    对话请求 { planId, message }
     *               planId 可空 → Service 自动用最新计划
     */
    @PostMapping("/chat")
    public Result<?> chat(
            @RequestHeader("X-User-Id") Long userId,
            @Valid @RequestBody ChatRequest req) {
        try {
            // Service.chat() 会：
            //   ① 确定使用的计划（传了用指定的，没传用最新的）
            //   ② 保存用户消息
            //   ③ 加载完整对话历史
            //   ④ 调用 AI（含上下文）
            //   ⑤ 保存 AI 回复
            //   ⑥ 返回 AI 回复
            StudyPlanMessage reply = studyPlanService.chat(userId, req.getPlanId(), req.getMessage());

            // 封装回复数据
            Map<String, Object> data = new LinkedHashMap<>();
            data.put("id", reply.getId());
            data.put("planId", reply.getPlanId());
            data.put("role", reply.getRole());            // "assistant"
            data.put("content", reply.getContent());       // AI 回复的文本
            data.put("createdAt", reply.getCreatedAt());
            return Result.ok(data);
        } catch (IllegalArgumentException e) {
            // 例如：用户还没有生成计划就尝试提问
            return Result.fail(e.getMessage());
        } catch (Exception e) {
            return Result.fail(500, "AI回复失败: " + e.getMessage());
        }
    }

    // ================================================================
    // 接口 4：获取某个计划的完整对话历史
    // ================================================================

    /**
     * ----------------------------------------------------------
     * GET /api/study-plan/chat/history?planId=1
     * ----------------------------------------------------------
     *
     * 【功能】
     * 加载某个备考计划下的所有对话消息，按时间升序排列
     *
     * 【调用时机】
     *   1. 页面首次加载计划时，同时加载对话历史
     *   2. 生成新计划后，加载该计划的初始对话（含 AI 生成的计划内容）
     *
     * 【请求示例】
     *   GET /api/study-plan/chat/history?planId=1
     *
     * 【响应示例】
     *   {
     *     "code": 200,
     *     "data": [
     *       { "id": 1, "planId": 1, "role": "assistant", "content": "## 📋 备考概览...",
     *         "createdAt": "2026-07-07T10:30:00" },
     *       { "id": 2, "planId": 1, "role": "user", "content": "英语基础差怎么办？",
     *         "createdAt": "2026-07-07T10:35:00" },
     *       { "id": 3, "planId": 1, "role": "assistant", "content": "根据你的计划...",
     *         "createdAt": "2026-07-07T10:35:30" }
     *     ]
     *   }
     *
     * 【返回格式说明】
     *   - 数组按 createdAt 升序（最早的在前面）
     *   - 第一条消息总是 role="assistant"（AI 生成的初始计划）
     *   - 后续 user 和 assistant 交替出现
     *   - 前端按此顺序渲染聊天消息列表
     *
     * @param planId 计划 ID（通过 URL 查询参数传递）
     */
    @GetMapping("/chat/history")
    public Result<?> getChatHistory(@RequestParam Long planId) {
        // 从数据库加载该计划的所有消息，按创建时间升序
        List<StudyPlanMessage> messages = studyPlanService.getChatHistory(planId);

        // 将实体列表转换为 Map 列表（不直接暴露 Entity 对象）
        List<Map<String, Object>> list = new ArrayList<>();
        for (StudyPlanMessage msg : messages) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", msg.getId());
            m.put("planId", msg.getPlanId());
            m.put("role", msg.getRole());          // "user" 或 "assistant"
            m.put("content", msg.getContent());     // 消息文本
            m.put("createdAt", msg.getCreatedAt()); // 发送时间
            list.add(m);
        }
        // 返回消息列表
        return Result.ok(list);
    }
}
