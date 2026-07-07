package com.example.demo.service;

import com.example.demo.dto.StudyPlanRequest;
import com.example.demo.entity.StudyPlan;
import com.example.demo.entity.StudyPlanMessage;
import com.example.demo.repository.StudyPlanMessageRepository;
import com.example.demo.repository.StudyPlanRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URI;
import java.net.http.*;
import java.time.Duration;
import java.util.*;

/**
 * ============================================================
 * 备考计划核心服务 — 整个 AI 备考功能的"大脑"
 * ============================================================
 *
 * 【这个 Service 负责什么？】
 *   1. Prompt Engineering  — 构造专业的 System Prompt 指导 AI 行为
 *   2. LLM API 调用        — 通过 HTTP 请求调用 DeepSeek 大模型
 *   3. 多轮对话管理         — 维护对话历史，构建上下文
 *   4. 数据持久化           — 将计划内容和对话记录存入 MySQL
 *
 * 【整体流程】
 *
 *   ① 生成计划
 *   用户参数 → buildSystemPrompt() → buildUserPrompt()
 *   → callLLM() 发 HTTP 请求到 DeepSeek
 *   → 保存 StudyPlan（计划） + StudyPlanMessage（初始消息）
 *
 *   ② 多轮对话
 *   用户提问 → 查历史消息 → 拼接完整 messages[]
 *   → callLLMChat() 发 HTTP 请求
 *   → 保存 StudyPlanMessage（用户消息 + AI 回复）
 *
 * 【@Service 注解】
 *   标记为 Spring 管理的 Service Bean
 *   Spring 启动时会扫描此类 → 创建单例实例 → 注入到 Controller
 *   默认是单例模式（整个应用只有一个 StudyPlanService 实例）
 *
 * 【为什么不用 @Autowired 字段注入？】
 *   本项目使用构造器注入（Constructor Injection）：
 *     public StudyPlanService(StudyPlanRepository pr, ...) { ... }
 *   好处：
 *     - 依赖不可变（final 字段）
 *     - 单元测试时可以直接 new 并传入 mock 对象
 *     - 避免字段注入的循环依赖问题
 *
 * 【@Value 注解】
 *   从 application.properties 中读取配置值注入到字段：
 *     @Value("${llm.api.key}")  → 读取 llm.api.key=sk-xxx
 *     @Value("${llm.model:deepseek-chat}")  → llm.model，如果没配置则默认 "deepseek-chat"
 *   冒号后面的值是默认值语法
 */
@Service
public class StudyPlanService {

    // ======================== 依赖注入 ========================

    /** 备考计划数据库操作 */
    private final StudyPlanRepository planRepository;

    /** 对话消息数据库操作 */
    private final StudyPlanMessageRepository messageRepository;

    /**
     * Jackson 的 JSON 序列化/反序列化工具
     * 用于：
     *   1. 将 Java Map 序列化为 JSON 字符串（构建 API 请求体）
     *   2. 将 API 返回的 JSON 字符串解析为 Java Map
     *   3. 构建 paramsDigest JSON 摘要
     */
    private final ObjectMapper objectMapper;

    // ======================== 配置注入 ========================

    /**
     * DeepSeek API 密钥
     * 从 application.properties 的 llm.api.key 配置项注入
     *
     * 【安全提示】
     * 当前直接写在配置文件中，生产环境应使用：
     *   - 环境变量：${LLM_API_KEY}
     *   - 密钥管理服务（如 AWS Secrets Manager）
     *   - Spring Cloud Config 的加密配置
     * 绝不能提交到公开的 Git 仓库！
     */
    @Value("${llm.api.key}")
    private String apiKey;

    /**
     * 大模型名称
     * 默认值 "deepseek-chat" 表示如果配置文件中没有 llm.model 则使用此默认值
     * 可替换为：deepseek-reasoner（推理模型）、gpt-4o、claude-sonnet-5 等
     */
    @Value("${llm.model:deepseek-chat}")
    private String model;

    /**
     * LLM 提供商标识
     * 当前仅支持 DeepSeek，预留此字段便于未来扩展多提供商
     * 可以据此字段切换不同的 API URL 和认证方式
     */
    @Value("${llm.provider:deepseek}")
    private String provider;

    // ======================== 常量 ========================

    /**
     * DeepSeek Chat Completions API 地址
     *
     * 这是 DeepSeek 兼容 OpenAI 接口格式的端点
     * 如果要换成 OpenAI，只需要改 URL 和 API Key：
     *   https://api.openai.com/v1/chat/completions
     *
     * 接口文档：https://platform.deepseek.com/api-docs
     */
    private static final String DEEPSEEK_URL = "https://api.deepseek.com/v1/chat/completions";

    // ======================== 构造器（依赖注入入口）========================

    /**
     * Spring 自动调用此构造器注入依赖
     *
     * @param planRepository    计划表 Repository
     * @param messageRepository 消息表 Repository
     * @param objectMapper      JSON 处理工具（由 JacksonConfig 提供 Bean）
     */
    public StudyPlanService(StudyPlanRepository planRepository,
                            StudyPlanMessageRepository messageRepository,
                            ObjectMapper objectMapper) {
        this.planRepository = planRepository;
        this.messageRepository = messageRepository;
        this.objectMapper = objectMapper;
    }

    // ======================== 公开方法 ========================

    /**
     * ----------------------------------------------------------
     * 方法1：生成或重新生成备考计划（核心方法）
     * ----------------------------------------------------------
     *
     * 【调用场景】
     *   - 用户首次创建备考计划
     *   - 用户修改参数后点击"重新生成"
     *
     * 【执行步骤】共 4 步
     *   ① buildSystemPrompt(req)  — 构造 System Prompt（告诉 AI 它是什么角色、怎么输出）
     *   ② callLLM(sysPrompt, userPrompt)  — 调用大模型，传入 System + User 两条消息
     *   ③ 保存 StudyPlan 到数据库  — 持久化计划的参数和 AI 生成的 Markdown
     *   ④ 保存第一条 assistant 消息  — 作为多轮对话的起点
     *
     * 【每次调用都创建新记录，不覆盖旧记录】
     *   原因：用户可能想对比不同参数下的不同方案
     *   例如：6 小时/天 vs 8 小时/天的计划有什么不同
     *
     * @param userId 当前登录用户的 ID（从 HTTP Header X-User-Id 获取）
     * @param req    前端传来的备考参数（距考天数、薄弱科目等）
     * @return       保存后的 StudyPlan 实体（包含 AI 生成的完整计划）
     * @throws Exception 网络异常、API 异常、JSON 解析异常等
     */
    public StudyPlan generatePlan(Long userId, StudyPlanRequest req) throws Exception {
        // ===== 第1步：构建系统提示词 =====
        // System Prompt 是整个 Prompt Engineering 的核心
        // 它告诉 AI："你是谁""你擅长什么""你需要输出什么格式的内容"
        String systemPrompt = buildSystemPrompt(req);

        // ===== 第2步：调用大模型生成备考计划 =====
        // buildUserPrompt(req) 把参数拼成用户的自然语言描述
        // callLLM() 发 HTTP POST 请求到 DeepSeek API
        // 返回的是 AI 生成的完整 Markdown 文本（数千字）
        String planContent = callLLM(systemPrompt, buildUserPrompt(req));

        // ===== 第3步：将计划保存到数据库 =====
        StudyPlan plan = new StudyPlan();
        plan.setUserId(userId);                          // 关联用户
        plan.setDaysUntilExam(req.getDaysUntilExam());   // 距考天数
        plan.setWeakSubjects(req.getWeakSubjects());      // 薄弱科目
        plan.setDailyHours(req.getDailyHours());          // 每日时间
        plan.setTargetScore(req.getTargetScore());        // 目标分数（可空）
        plan.setExamType(req.getExamType());              // 考试类型
        plan.setPlanContent(planContent);                 // AI 生成的 Markdown
        plan.setParamsDigest(buildParamsDigest(req));     // 参数 JSON 摘要

        // save() 方法：
        //   - plan.id 为 null → JPA 执行 INSERT
        //   - @PrePersist 自动设置 createdAt/updatedAt
        //   - 返回的 plan 对象中包含数据库生成的自增 ID
        plan = planRepository.save(plan);

        // ===== 第4步：保存第一条 assistant 消息（多轮对话的起点）=====
        // 生成计划的同时把 AI 的输出作为对话的第一条消息
        // 这样用户后续提问时，历史中已经有计划内容作为上下文
        StudyPlanMessage msg = new StudyPlanMessage();
        msg.setPlanId(plan.getId());       // 关联刚创建的计划
        msg.setRole("assistant");          // 角色为 AI
        msg.setContent(planContent);       // 完整的计划 Markdown 内容
        messageRepository.save(msg);

        return plan;
    }

    /**
     * ----------------------------------------------------------
     * 方法2：获取用户最新的备考计划
     * ----------------------------------------------------------
     *
     * 【调用场景】
     *   - 用户登录后，前端自动请求最新计划
     *   - 前端路由到备考计划页面时加载已有计划
     *   - 多轮对话时 planId 未传，默认找最新计划
     *
     * 【查询逻辑】
     *   findTopByUserIdOrderByCreatedAtDesc(userId)
     *     → WHERE user_id = ? ORDER BY created_at DESC LIMIT 1
     *   返回最新创建的那条计划
     *
     * @param userId 用户 ID
     * @return 最新的 StudyPlan，如果用户从未生成过则返回 null
     */
    public StudyPlan getLatestPlan(Long userId) {
        return planRepository.findTopByUserIdOrderByCreatedAtDesc(userId).orElse(null);
    }

    /**
     * ----------------------------------------------------------
     * 方法3：多轮对话 — 用户提问，AI 基于现有计划回答（核心方法）
     * ----------------------------------------------------------
     *
     * 【多轮对话的核心逻辑】
     * 一个完整的对话流程：
     *
     *   Step 1 — 用户发送消息 "英语基础差怎么办？"
     *     → 保存为 user 类型的消息到数据库
     *
     *   Step 2 — 从数据库加载该计划的全部历史消息
     *     包括：初始计划(assistant) + 之前的问答(user+assistant交替)
     *
     *   Step 3 — 调用 callLLMChat()
     *     将历史消息全部拼入 messages[] 数组中
     *     System Prompt 中包含该学生的完整计划
     *     让 AI 基于计划的上下文来回答
     *
     *   Step 4 — 保存 AI 回复为 assistant 类型的消息
     *     返回给前端展示
     *
     * 【为什么要把完整计划注入 System Prompt？】
     *   如果只告诉 AI"回答备考问题"，它的回答是泛泛的
     *   把当前学生的具体计划注入后，AI 能回答：
     *     "根据你的计划，英语每天安排了 1.5 小时，其中周三和周五
     *      各有一段 30 分钟的阅读专项训练。如果觉得不够，
     *      可以把周日下午的复盘时间减 30 分钟加到英语上..."
     *   这样的回答才是有价值的个性化建议
     *
     * @param userId      当前用户 ID
     * @param planId      指定对话的计划 ID（可空，空则用最新计划）
     * @param userMessage 用户发送的消息文本
     * @return AI 回复的消息实体
     * @throws Exception
     */
    public StudyPlanMessage chat(Long userId, Long planId, String userMessage) throws Exception {
        // ----- Step 1：确定使用哪个计划 -----
        StudyPlan plan;
        if (planId != null) {
            // 如果前端指定了 planId，直接用
            plan = planRepository.findById(planId).orElse(null);
        } else {
            // 如果没指定，自动找用户最新的计划
            plan = getLatestPlan(userId);
        }
        if (plan == null) {
            // 两种情况都会进入这里：
            //   - 用户从未生成过任何计划
            //   - 用户生成过但 planId 对应的计划已被删除
            throw new IllegalArgumentException("请先生成备考计划，再进行提问");
        }

        // ----- Step 2：保存用户消息到数据库 -----
        // 先保存用户消息，这样后续查历史时包含本条消息
        StudyPlanMessage userMsg = new StudyPlanMessage();
        userMsg.setPlanId(plan.getId());
        userMsg.setRole("user");
        userMsg.setContent(userMessage);
        messageRepository.save(userMsg);

        // ----- Step 3：加载完整的对话历史 -----
        // 数据库中的消息按 created_at ASC 排列
        // 包含：初始计划(assistant) → 用户提问1(user) → AI回答1(assistant)
        //       → ... → 刚才保存的用户消息(user)
        // 这些全部作为上下文传给 AI
        List<StudyPlanMessage> history = messageRepository.findByPlanIdOrderByCreatedAtAsc(plan.getId());

        // ----- Step 4：调用 AI 进行多轮对话 -----
        String reply = callLLMChat(plan, history, userMessage);

        // ----- Step 5：保存 AI 回复到数据库 -----
        StudyPlanMessage assistantMsg = new StudyPlanMessage();
        assistantMsg.setPlanId(plan.getId());
        assistantMsg.setRole("assistant");   // AI 的回复
        assistantMsg.setContent(reply);
        messageRepository.save(assistantMsg);

        // 返回 AI 回复，前端将其添加到聊天界面
        return assistantMsg;
    }

    /**
     * ----------------------------------------------------------
     * 方法4：获取某个计划的完整对话历史
     * ----------------------------------------------------------
     *
     * 【调用场景】
     *   - 前端加载备考计划页面时，同时加载对话历史展示
     *   - 用户切换到之前生成的计划，加载对应的对话记录
     *
     * 【返回顺序】
     *   按 created_at ASC 升序返回
     *   前端按此顺序渲染消息列表，保证时间序正确
     *
     * @param planId 计划 ID
     * @return 该计划的所有消息（按时间升序）
     */
    public List<StudyPlanMessage> getChatHistory(Long planId) {
        return messageRepository.findByPlanIdOrderByCreatedAtAsc(planId);
    }

    // ======================== 私有方法 ========================

    // ================================================================
    // 以下私有方法是本 Service 的核心实现细节
    // 涵盖了 Prompt Engineering 和 LLM API 调用的全部逻辑
    // ================================================================

    /**
     * ----------------------------------------------------------
     * 构造 System Prompt（系统提示词）— Prompt Engineering 的核心
     * ----------------------------------------------------------
     *
     * 【什么是 System Prompt？】
     * 在 Chat Completions API 中，每条消息有一个 role 字段：
     *   role="system"    — 系统级指令，定义 AI 的行为边界和输出格式
     *   role="user"      — 用户说的话
     *   role="assistant" — AI 的回复
     *
     * System Prompt 是最先发给 AI 的消息，用于：
     *   1. 设定 AI 的身份角色（"你是谁"）
     *   2. 明确能力范围（"你擅长什么"）
     *   3. 约束输出格式（"输出应该是什么结构"）
     *   4. 制定行为规则（"要遵守什么规范"）
     *
     * 【为什么 System Prompt 要写这么长？】
     *   - 大模型对详细指令的遵循度远高于简短指令
     *   - 明确的结构约束能保证每次输出格式一致（前端才好渲染）
     *   - 列出"必须包含"的内容能避免 AI 遗漏关键部分
     *   - 硬性规则（如"精确到 0.5 小时"）能防止 AI 给出模糊建议
     *
     * 【三段式 Prompt 结构】
     *   ① 角色定义  — 你是谁，你的专业背景是什么
     *   ② 输出结构  — 你必须输出哪 7 个部分
     *   ③ 行为规范  — 你要遵守哪些具体规则
     *
     * @param req 用户输入的备考参数
     * @return 完整的 System Prompt 文本
     */
    private String buildSystemPrompt(StudyPlanRequest req) {
        StringBuilder sb = new StringBuilder();

        // ===== 第一段：角色定义 =====
        // 给 AI 一个明确的专业身份，提高回答质量和专业度
        // "10年以上经验"是为了让 AI 输出更有深度的内容，不是写实的
        sb.append("你是一位专业的备考规划师，拥有10年以上的考研/考公/考证辅导经验。");
        sb.append("你的任务是根据学生提供的个人情况，生成一份详细的、可执行的每周备考时间分配表。\n\n");

        // ===== 能力描述 =====
        // 告诉 AI 它擅长什么，引导 AI 从这些角度思考
        // 每条能力对应后续输出的一个章节
        sb.append("## 你的专业能力\n");
        sb.append("- 根据考试类型、剩余天数、薄弱科目，科学分配每天的学习时间\n");
        // 「」是书名号/引号的中文替代，避免 Java 字符串中的引号冲突
        sb.append("- 遵循「前期打基础、中期强化突破、后期冲刺模考」的三阶段备考节奏\n");
        sb.append("- 能够针对不同科目特点给出具体的学习方法和资料建议\n");
        sb.append("- 考虑复习的遗忘曲线，合理穿插复习和预习时间\n\n");

        // ===== 第二段：输出结构约束 =====
        // 这是最关键的部分 —— 明确要求 AI 输出 7 个结构化章节
        // 每个章节都有具体的格式和内容要求
        // 这样前端拿到 Markdown 后可以按预期渲染
        sb.append("## 输出要求\n");
        sb.append("请用Markdown格式输出，严格包含以下结构：\n\n");

        // 章节 1 — 概览表：让用户一眼看清自己的备考状态
        sb.append("### 📋 备考概览\n");
        sb.append("用表格展示：考试类型、距离考试天数、每日可用时间、薄弱科目、目标分数\n\n");

        // 章节 2 — 三阶段划分：体现"前期→中期→后期"的科学备考方法
        sb.append("### 📅 三阶段时间规划\n");
        sb.append("将总天数划分为基础期、强化期、冲刺期三个阶段，说明每个阶段的天数范围和核心目标\n\n");

        // 章节 3 — 每日时间表：最核心的产出，精确到每小时的安排
        sb.append("### 📊 每日时间分配表\n");
        sb.append("用表格展示每天各科目的学习时间分配（单位：小时），必须满足：\n");
        sb.append("- 各科目时间之和 ≤ 每日可用时间\n");
        sb.append("- 薄弱科目分配时间应多于优势科目\n");
        sb.append("- 每天预留适当的休息和复盘时间\n");
        sb.append("- 按周循环展示，覆盖一周7天\n\n");

        // 章节 4 — 周重点：让计划不是死板的重复，而是动态推进
        sb.append("### 🎯 每周学习重点\n");
        sb.append("按周列出每周的学习重点和目标，确保循序渐进\n\n");

        // 章节 5 — 科目建议：针对薄弱科目的具体提升方案
        sb.append("### 📝 科目备考建议\n");
        sb.append("针对每个科目（特别是薄弱科目），给出具体的：\n");
        sb.append("- 推荐学习资料和教材\n");
        sb.append("- 学习方法与技巧\n");
        sb.append("- 常见误区和避坑指南\n");
        sb.append("- 推荐的网课/题库资源\n\n");

        // 章节 6 — 自检清单：帮助学生自我监督进度
        sb.append("### ✅ 每周自检清单\n");
        sb.append("提供一份每周自我检查的清单模板，帮助学生跟踪进度\n\n");

        // 章节 7 — 心态建议：备考不仅是知识战，也是心理战
        sb.append("### 💡 心态调整建议\n");
        sb.append("针对备考不同阶段给出心态管理建议\n\n");

        // ===== 第三段：行为规范 =====
        // 硬性规则，约束 AI 的输出质量和风格
        sb.append("## 注意事项\n");
        sb.append("- 时间分配必须精确到0.5小时\n");             // 避免"大约1-2小时"这种模糊表述
        sb.append("- 内容要具体、可操作，避免空泛的套话\n");       // 要能用，不是听着有道理但没法执行
        sb.append("- 用积极鼓励的语气，增强学生的信心\n");          // 情绪价值很重要
        sb.append("- 如果学生指定了考试类型，请针对该考试的特点定制建议\n");
        sb.append("- 在回复末尾，主动询问学生是否有任何疑问，鼓励多轮交流");
        // ↑ 最后这条很重要 —— 引导用户进入多轮对话流程

        // 将 StringBuilder 的内容转为不可变字符串返回
        return sb.toString();
    }

    /**
     * ----------------------------------------------------------
     * 构造 User Prompt（用户消息）
     * ----------------------------------------------------------
     *
     * 【System Prompt vs User Prompt】
     *   System Prompt — 角色设定 + 输出规范（每次相同）
     *   User Prompt   — 具体的用户数据和需求（每次不同）
     *
     * 将两者分开的好处：
     *   - System Prompt 可以复用，只需要替换 User Prompt
     *   - 符合 Chat Completions API 的 messages 数组设计
     *   - 明确的角色分离让 AI 理解更准确
     *
     * @param req 用户输入的备考参数
     * @return 结构化的用户消息文本
     */
    private String buildUserPrompt(StudyPlanRequest req) {
        StringBuilder sb = new StringBuilder();
        sb.append("请为我生成一份详细的备考计划，以下是我的情况：\n\n");

        // 逐个拼接用户参数，用 "- " 列表格式让 AI 清晰解析
        // 考试类型如果用户没填，默认为"考研"
        sb.append("- 考试类型：").append(req.getExamType() != null ? req.getExamType() : "考研").append("\n");

        // 距考天数 — 最关键的参数，决定了整个计划的时间框架
        sb.append("- 距离考试还有：").append(req.getDaysUntilExam()).append(" 天\n");

        // 薄弱科目 — AI 会据此倾斜时间分配
        sb.append("- 薄弱科目：").append(req.getWeakSubjects()).append("\n");

        // 每日可用时间 — 决定了每天时间表的容量上限
        sb.append("- 每天可以用于学习的时间：").append(req.getDailyHours()).append(" 小时\n");

        // 目标分数是可选的，有则拼接
        if (req.getTargetScore() != null) {
            sb.append("- 目标分数：").append(req.getTargetScore()).append(" 分\n");
        }

        // 结尾引导语 — 激发 AI 的生成动力
        sb.append("\n请按照你的专业标准，为我生成完整的备考时间分配表！");
        return sb.toString();
    }

    /**
     * ----------------------------------------------------------
     * 调用 LLM 生成初始备考计划
     * ----------------------------------------------------------
     *
     * 【为什么独立成一个方法？】
     *   生成计划和对话答疑用的是同一个 API 但参数不同
     *   独立方法便于维护不同的逻辑
     *
     * 【messages 数组结构】
     *   messages[0] = { role: "system", content: "你是一位专业的备考规划师..." }
     *   messages[1] = { role: "user",   content: "请为我生成备考计划，我的情况是..." }
     *
     * AI 收到这两条消息后，会根据 System Prompt 的角色设定和输出规范，
     * 结合 User Prompt 中的具体参数，生成完整的 Markdown 备考计划
     *
     * @param systemPrompt 系统提示词（角色 + 输出规范）
     * @param userPrompt   用户消息（具体参数）
     * @return AI 生成的完整 Markdown 文本
     * @throws Exception 网络/API/解析异常
     */
    private String callLLM(String systemPrompt, String userPrompt) throws Exception {
        // ArrayList 保持插入顺序，messages[0] 必须是 system，messages[1] 必须是 user
        List<Map<String, String>> messages = new ArrayList<>();

        // Map.of() 创建不可变的 Map（Java 9+），简洁高效
        // 等价于：new HashMap<>() {{ put("role","system"); put("content",systemPrompt); }}
        messages.add(Map.of("role", "system", "content", systemPrompt));
        messages.add(Map.of("role", "user", "content", userPrompt));

        // 发送 HTTP 请求到 DeepSeek API，解析返回的 AI 文本
        return doAPICall(messages);
    }

    /**
     * ----------------------------------------------------------
     * 调用 LLM 进行多轮对话
     * ----------------------------------------------------------
     *
     * 【和 callLLM() 的关键区别】
     *   1. System Prompt 不同 — 此处注入已生成计划的内容
     *   2. messages 数量不同 — 包含完整历史消息（可能 10+ 条）
     *   3. 上下文更丰富 — AI 能看到之前的对话，回答更具针对性
     *
     * 【System Prompt 设计思路】
     *   把已经为该学生生成的完整计划（plan.getPlanContent()）
     *   直接塞进 System Prompt 中。
     *   → AI 就能引用计划原文中的内容来回答
     *   → 例如："你周二下午有 1 小时的英语阅读练习，可以把这部分... "
     *
     * 【历史消息处理】
     *   数据库中的历史消息已经包含了"初始计划 + 所有问答"
     *   把它们全部作为 messages[] 发送给 API
     *   API 会将整个 messages 数组作为上下文来理解
     *
     * @param plan           备考计划实体（包含已生成的 Markdown 内容）
     * @param history        完整的对话历史（含刚保存的用户消息）
     * @param currentQuestion 当前用户问题（已包含在 history 最后一条）
     * @return AI 的回复文本
     * @throws Exception
     */
    private String callLLMChat(StudyPlan plan, List<StudyPlanMessage> history, String currentQuestion) throws Exception {
        List<Map<String, String>> messages = new ArrayList<>();

        // ===== 构造多轮对话的 System Prompt =====
        // 核心思路：System Prompt = 基础角色设定 + 已生成的完整计划
        // 这样 AI 就能基于计划内容做个性化回答
        String sysPrompt = "你是一位专业的备考规划师。以下是已经为该学生生成的备考计划：\n\n" +
                plan.getPlanContent() +          // ← 把完整的 Markdown 计划原文嵌入
                "\n\n---\n\n" +                  // ← 分隔线，清晰区分计划内容和指令
                "基于以上备考计划，请针对学生的问题进行解答。你需要：\n" +
                "1. 结合计划中的具体安排来回答问题\n" +       // 不能脱离计划泛泛而谈
                "2. 如果学生询问如何执行计划，给出具体的操作建议\n" +
                "3. 如果学生觉得计划不合理，可以建议他们调整参数重新生成\n" +  // 引导回到参数调整 → 重新生成的流程
                "4. 保持专业、耐心、鼓励的态度\n" +
                "5. 回复要简洁有针对性，不要重复输出整个计划";   // 防止每次都输出几千字的计划原文

        // 添加 System Prompt
        messages.add(Map.of("role", "system", "content", sysPrompt));

        // ===== 添加完整的历史消息 =====
        // 历史消息按 created_at ASC 排列，顺序是：
        //   assistant（初始计划）→ user（第1个问题）→ assistant（第1个回答）
        //   → user（第2个问题）→ ...
        //   → user（刚保存的当前问题）
        // 全部加入 messages 数组，API 会把它们作为完整上下文理解
        for (StudyPlanMessage msg : history) {
            messages.add(Map.of("role", msg.getRole(), "content", msg.getContent()));
        }

        // 发送 HTTP 请求
        return doAPICall(messages);
    }

    /**
     * ----------------------------------------------------------
     * 实际调用 LLM API 的底层方法（最关键的网络请求部分）
     * ----------------------------------------------------------
     *
     * 【API 协议说明】
     * DeepSeek 的 Chat Completions API 完全兼容 OpenAI 的接口格式
     * 这意味着只需要修改 URL 和 API Key，就能无缝切换到 OpenAI
     *
     * 请求体格式（JSON）：
     * {
     *   "model": "deepseek-chat",
     *   "messages": [
     *     { "role": "system", "content": "..." },
     *     { "role": "user", "content": "..." },
     *     ...
     *   ],
     *   "temperature": 0.7,
     *   "max_tokens": 4096,
     *   "stream": false
     * }
     *
     * 响应体格式（JSON）：
     * {
     *   "id": "chatcmpl-xxx",
     *   "choices": [
     *     {
     *       "index": 0,
     *       "message": {
     *         "role": "assistant",
     *         "content": "（AI 生成的完整回答）"
     *       },
     *       "finish_reason": "stop"
     *     }
     *   ],
     *   "usage": { "prompt_tokens": 1234, "completion_tokens": 567 }
     * }
     *
     * 【为什么使用 JDK 自带的 HttpClient 而不是第三方库？】
     *   1. JDK 11+ 内置 java.net.http.HttpClient，无需额外依赖
     *   2. 支持 HTTP/2、异步请求、超时设置等现代特性
     *   3. 对于简单的 POST JSON + 读响应场景完全够用
     *   4. 减少依赖冲突的风险（如 OkHttp 版本不兼容）
     *   如果业务复杂（重试、熔断、负载均衡），建议改用 RestTemplate 或 WebClient
     *
     * 【参数说明】
     *   model       — 模型名称，不同模型擅长不同任务
     *   messages    — 对话消息列表，按 role 区分角色
     *   temperature — 随机性控制（0~2），0.7 保持适度创造力
     *                 值越高回答越有创意但越不稳定
     *                 值越低回答越稳定但可能单调
     *   max_tokens  — 最大输出 token 数，4096 足够生成完整计划
     *   stream      — false 表示一次性返回，true 表示流式逐字返回
     *                 流式能提升用户体验（看起来更快），但解析更复杂
     *
     * @param messages 完整的消息列表 [system, user, assistant, user, ...]
     * @return AI 返回的文本内容
     * @throws Exception 网络超时、API 错误、JSON 解析失败等
     */
    private String doAPICall(List<Map<String, String>> messages) throws Exception {
        // ----- 1. 构建请求体（Java Map → JSON 字符串） -----
        Map<String, Object> body = new LinkedHashMap<>();  // LinkedHashMap 保持字段插入顺序
        body.put("model", model);          // 模型名称，从配置注入
        body.put("messages", messages);    // 消息数组
        body.put("temperature", 0.7);      // 随机性：0.7 在创造力和稳定性之间平衡
        body.put("max_tokens", 4096);      // 最大输出长度（1 token ≈ 1-2 个中文字符）
        body.put("stream", false);         // 不使用流式输出，等完整结果

        // ObjectMapper.writeValueAsString() — 将 Java 对象序列化为 JSON 字符串
        // 例如 Map { "model": "deepseek-chat", ... }
        //   →  "{"model":"deepseek-chat","messages":[...],...}"
        String jsonBody = objectMapper.writeValueAsString(body);

        // ----- 2. 创建 HTTP 客户端 -----
        // HttpClient 是 JDK 11+ 内置的 HTTP 客户端
        // connectTimeout — TCP 连接超时（30 秒）
        HttpClient client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(30))
                .build();

        // ----- 3. 构建 HTTP 请求 -----
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(DEEPSEEK_URL))                     // API 地址
                .header("Content-Type", "application/json")         // 请求体类型
                .header("Authorization", "Bearer " + apiKey)        // 认证头（Bearer Token）
                .timeout(Duration.ofSeconds(120))                   // 整体请求超时（120秒）
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody)) // POST 请求 + JSON 体
                .build();

        // ----- 4. 发送请求并获取响应 -----
        // client.send() 是同步阻塞方法，会等待 API 返回完整响应
        // HttpResponse.BodyHandlers.ofString() — 将响应体解析为 String
        // 如果是流式输出（stream=true），需要用 BodyHandlers.ofLines() 逐行处理
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        // ----- 5. 检查 HTTP 状态码 -----
        // API 正常返回 200，其他状态码表示错误：
        //   401 — API Key 无效
        //   429 — 请求过于频繁（触发限流）
        //   500 — DeepSeek 服务器内部错误
        if (response.statusCode() != 200) {
            throw new IOException("LLM API 调用失败，状态码: " + response.statusCode() + "，响应: " + response.body());
        }

        // ----- 6. 解析响应 JSON，提取 AI 回复内容 -----
        // ObjectMapper.readValue() — 将 JSON 字符串反序列化为 Java Map
        // 响应结构：{ "choices": [ { "message": { "content": "..." } } ] }

        // @SuppressWarnings("unchecked") — 抑制泛型转换的编译警告
        // 因为 objectMapper.readValue() 返回的是原始 Map 类型
        // 强转为 Map<String, Object> 时编译器无法验证类型安全

        @SuppressWarnings("unchecked")
        Map<String, Object> respMap = objectMapper.readValue(response.body(), Map.class);

        // 从根 Map 中取出 "choices" 数组
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> choices = (List<Map<String, Object>>) respMap.get("choices");

        // 安全检查：choices 数组不能为空
        if (choices == null || choices.isEmpty()) {
            throw new IOException("LLM 返回内容为空");
        }

        // choices[0] → "message" → "content" 是 AI 回复的实际文本
        @SuppressWarnings("unchecked")
        Map<String, Object> message = (Map<String, Object>) choices.get(0).get("message");
        return (String) message.get("content");
    }

    /**
     * ----------------------------------------------------------
     * 构建参数摘要（JSON 格式）
     * ----------------------------------------------------------
     *
     * 【作用】
     * 将用户输入的关键参数序列化为 JSON 字符串存储
     *
     * 生成示例：
     *   {
     *     "days": 180,
     *     "subjects": "英语,数学",
     *     "hours": 6.0,
     *     "score": 400,
     *     "examType": "考研"
     *   }
     *
     * 【用途】
     * 1. 未来可对比新旧参数判断是否需要重新生成
     * 2. 在计划列表页展示每个计划对应的参数
     * 3. 数据分析和用户行为统计
     *
     * @param req 用户输入的备考参数
     * @return JSON 字符串，序列化失败时返回空字符串（不阻断主流程）
     */
    private String buildParamsDigest(StudyPlanRequest req) {
        try {
            // LinkedHashMap 保持字段插入顺序，JSON 输出更整齐
            Map<String, Object> params = new LinkedHashMap<>();
            params.put("days", req.getDaysUntilExam());
            params.put("subjects", req.getWeakSubjects());
            params.put("hours", req.getDailyHours());
            params.put("score", req.getTargetScore());        // 可空，序列化为 null
            params.put("examType", req.getExamType());
            return objectMapper.writeValueAsString(params);
        } catch (JsonProcessingException e) {
            // JSON 序列化失败（几乎不可能发生，因为数据很简单）
            // 返回空字符串，不影响主流程
            return "";
        }
    }
}
