package com.example.demo.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * ============================================================
 * Jackson JSON 序列化配置类
 * ============================================================
 *
 * 【为什么需要这个配置类？】
 *
 * 在 Spring Boot 4.1.0 中，Spring 不会自动注册 ObjectMapper Bean。
 * 而 StudyPlanService 需要通过构造器注入 ObjectMapper 来：
 *   1. 将 Java 对象序列化为 JSON 字符串（构建 API 请求体）
 *   2. 将 API 返回的 JSON 字符串反序列化为 Java 对象（解析响应）
 *
 * 没有这个配置类时，启动会报错：
 *   "No qualifying bean of type 'com.fasterxml.jackson.databind.ObjectMapper' available"
 *
 * 【@Configuration 注解】
 * 标记这是一个 Spring 配置类
 * Spring 启动时会扫描 @Configuration 类中的所有 @Bean 方法
 * 将返回值注册为 Spring 容器中的 Bean
 *
 * 【@Bean 注解】
 * 标记方法的返回值需要被 Spring 容器管理
 * 方法名 objectMapper 默认作为 Bean 的名称
 * 其他类中可以通过以下方式获取这个 Bean：
 *   - 构造器注入：public SomeService(ObjectMapper objectMapper) { ... }
 *   - @Autowired 字段注入：@Autowired private ObjectMapper objectMapper;
 *   - @Value 或 @Resource 注解
 *
 * 【ObjectMapper 是什么？】
 * Jackson 库的核心类，负责 JSON ↔ Java 对象的双向转换：
 *   - 序列化（Java → JSON）：objectMapper.writeValueAsString(obj)
 *   - 反序列化（JSON → Java）：objectMapper.readValue(jsonStr, Class)
 *
 * 【Spring Boot 中的 ObjectMapper】
 * Spring Boot 内部也会用到 Jackson 来做：
 *   - Controller 返回对象的 JSON 序列化（@ResponseBody）
 *   - 请求体 JSON 的反序列化（@RequestBody）
 * 但那个是 Spring 内部的 ObjectMapper，不会自动暴露为 Bean
 * 所以我们显式创建一个 Bean 供 Service 层使用
 *
 * 【扩展空间】
 * 可以在此配置 ObjectMapper 的行为：
 *   objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
 *     → 忽略 JSON 中的多余字段而非报错
 *   objectMapper.setSerializationInclusion(Include.NON_NULL);
 *     → 序列化时忽略值为 null 的字段
 *   objectMapper.registerModule(new JavaTimeModule());
 *     → 支持 Java 8 时间类型（LocalDateTime 等）的序列化
 */
@Configuration
public class JacksonConfig {

    /**
     * 创建 ObjectMapper Bean
     *
     * Spring 容器启动时调用此方法，将返回的 ObjectMapper 实例
     * 注册为单例 Bean（默认作用域为 singleton）
     * 整个应用中只有一个 ObjectMapper 实例，线程安全
     *
     * @return ObjectMapper 实例
     */
    @Bean
    public ObjectMapper objectMapper() {
        // 使用默认构造器创建即可
        // 未来可以在此配置日期格式、忽略未知字段等
        return new ObjectMapper();
    }
}
