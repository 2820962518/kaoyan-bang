package com.example.demo.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * ============================================================
 * 备考计划多轮对话的请求 DTO
 * ============================================================
 *
 * 【作用】
 * 接收前端用户发送的对话消息
 *
 * 【业务场景】
 * 用户查看备考计划后，在右侧的聊天框中输入问题并发送，
 * 前端将消息内容和计划 ID 封装为此 DTO 发送到后端
 *
 * 【数据流】
 *   前端聊天输入框 → JSON → ChatRequest
 *   → Controller 校验 → Service.chat() 处理
 *   → 查历史消息 → 拼入 Prompt → 调 AI → 保存回复 → 返回
 *
 * 【planId 为什么可空？】
 *   如果前端传来 planId，使用指定的计划
 *   如果没传（null），Service 会自动查找用户最新的计划
 *   这样前端在用户刚生成完计划时，可以不传 planId
 *   减少前端需要维护的状态
 */
@Data
public class ChatRequest {

    /**
     * 对话所属的备考计划 ID（可选）
     *
     * 前端两种传法：
     *   1. 明确传 planId → 在该计划下进行对话
     *   2. 不传（null） → 后端自动找用户最新的计划
     *
     * 没有加 @NotNull，因为 Service 层有容错逻辑：
     *   if (planId != null) → 用指定计划
     *   else → 用最新计划
     *   如果都找不到 → 抛出异常提示"请先生成备考计划"
     */
    private Long planId;

    /**
     * 用户发送的消息内容
     *
     * 【@NotBlank】 — 必须传且不能为空/纯空格
     *   message 是对话的核心数据，没有内容则无法调用 AI
     *
     * 典型的消息内容场景：
     *   - "英语基础很差，应该怎么分配时间？"
     *   - "可以帮我调整一下周末的安排吗？"
     *   - "如何高效利用碎片时间？"
     *   - "考前一个月应该重点复习什么？"
     *
     * 消息会以 role="user" 存入 study_plan_message 表，
     * 成为多轮对话历史的一部分
     */
    @NotBlank(message = "消息内容不能为空")
    private String message;
}
