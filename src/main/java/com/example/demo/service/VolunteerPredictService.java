package com.example.demo.service;

import com.example.demo.dto.VolunteerPredictResponse;
import com.example.demo.dto.VolunteerPredictResponse.Alternative;
import com.example.demo.entity.*;
import com.example.demo.repository.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.*;

@Service
public class VolunteerPredictService {

    private final UniversityRepository universityRepo;
    private final MajorRepository majorRepo;
    private final AdmissionScoreRepository scoreRepo;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @Value("${llm.provider:}")
    private String provider;

    @Value("${llm.api.key:}")
    private String apiKey;

    @Value("${llm.model:deepseek-chat}")
    private String model;

    public VolunteerPredictService(UniversityRepository universityRepo,
                                    MajorRepository majorRepo,
                                    AdmissionScoreRepository scoreRepo) {
        this.universityRepo = universityRepo;
        this.majorRepo = majorRepo;
        this.scoreRepo = scoreRepo;
        this.restTemplate = new RestTemplate();
        this.objectMapper = new ObjectMapper();
    }

    public VolunteerPredictResponse predict(Long universityId, Long majorId,
                                             Integer estimatedScore, Integer targetYear) {
        University targetUni = universityRepo.findById(universityId).orElse(null);
        Major targetMajor = majorRepo.findById(majorId).orElse(null);
        if (targetUni == null || targetMajor == null) return null;

        // 1. 查数据库：精确获取目标院校专业的历史数据
        List<AdmissionScore> targetScores = scoreRepo
                .findByUniversityIdAndMajorIdOrderByYearDesc(universityId, majorId);

        // 2. 查数据库：同层次同类别备选院校，用于推荐
        List<University> peerUniversities = findPeerUniversities(targetUni, targetMajor);

        // 3. 拼接提示词（纯DB数据，不用RAG）
        int year = targetYear != null ? targetYear : 2026;
        String context = buildContext(targetUni, targetMajor, estimatedScore, year,
                targetScores, peerUniversities);

        // 4. 调用 LLM 或降级规则引擎
        if (apiKey != null && !apiKey.isBlank()) {
            try {
                String llmJson = callLLM(context);
                VolunteerPredictResponse result = objectMapper.readValue(llmJson, VolunteerPredictResponse.class);
                result.setRawDataSummary("AI模型: " + model
                        + " | 精确匹配: " + targetScores.size() + "条历史数据"
                        + " | 备选院校: " + peerUniversities.size() + "所");
                return result;
            } catch (Exception e) {
                System.err.println("LLM调用失败，降级规则引擎: " + e.getMessage());
            }
        }
        return ruleBasedPredict(targetUni, targetMajor, estimatedScore, targetScores, peerUniversities);
    }

    // ================== 查数据库：找同层次备选院校 ==================

    /**
     * 查找同类型、同类别、分数段相近的院校作为备选
     */
    private List<University> findPeerUniversities(University targetUni, Major targetMajor) {
        // 获取目标院校专业的最新平均分，作为参考分数段
        List<AdmissionScore> targetScores = scoreRepo
                .findByUniversityIdAndMajorIdOrderByYearDesc(targetUni.getId(), targetMajor.getId());
        BigDecimal refScore = null;
        if (!targetScores.isEmpty() && targetScores.get(0).getAvgScore() != null) {
            refScore = targetScores.get(0).getAvgScore();
        }

        // 查同类型院校
        List<University> sameType = targetUni.getType() != null
                ? universityRepo.findByTypeContaining(targetUni.getType().replaceAll("985|211|双一流", "").trim())
                : universityRepo.findAll();

        // 按地址查同省院校补充
        List<University> sameProvince = targetUni.getProvince() != null
                ? universityRepo.findByProvince(targetUni.getProvince())
                : List.of();

        // 合并去重
        Set<Long> seenIds = new HashSet<>();
        seenIds.add(targetUni.getId());
        List<University> peers = new ArrayList<>();
        for (University u : sameType) {
            if (seenIds.add(u.getId())) peers.add(u);
        }
        for (University u : sameProvince) {
            if (seenIds.add(u.getId())) peers.add(u);
        }

        // 如果有参考分数，按分数接近度排序；否则保持原序
        if (refScore != null && !peers.isEmpty()) {
            final BigDecimal finalRefScore = refScore;
            Map<Long, BigDecimal> scoreMap = new HashMap<>();
            for (University u : peers) {
                List<Major> majors = majorRepo.findByUniversityId(u.getId());
                BigDecimal closestScore = null;
                for (Major m : majors) {
                    List<AdmissionScore> scores = scoreRepo
                            .findByUniversityIdAndMajorIdOrderByYearDesc(u.getId(), m.getId());
                    if (!scores.isEmpty() && scores.get(0).getAvgScore() != null) {
                        BigDecimal s = scores.get(0).getAvgScore();
                        if (closestScore == null || s.subtract(finalRefScore).abs()
                                .compareTo(closestScore.subtract(finalRefScore).abs()) < 0) {
                            closestScore = s;
                        }
                    }
                }
                if (closestScore != null) scoreMap.put(u.getId(), closestScore);
            }
            peers.sort(Comparator.comparing(
                    u -> scoreMap.containsKey(u.getId())
                            ? scoreMap.get(u.getId()).subtract(finalRefScore).abs()
                            : BigDecimal.valueOf(999)));
        }

        return peers;
    }

    // ================== 拼接提示词 ==================

    private String buildContext(University targetUni, Major targetMajor,
                                Integer estimatedScore, Integer targetYear,
                                List<AdmissionScore> targetScores,
                                List<University> peerUniversities) {
        StringBuilder sb = new StringBuilder();
        sb.append("【目标院校】").append(targetUni.getName())
                .append("（").append(targetUni.getType()).append("，").append(targetUni.getProvince()).append("）\n");
        sb.append("【目标专业】").append(targetMajor.getName())
                .append("（").append(targetMajor.getCategory()).append("）\n");
        sb.append("【预估分数】").append(estimatedScore).append("分\n");
        sb.append("【目标年份】").append(targetYear).append("年\n\n");

        // 该院校专业历史录取数据（DB直查）
        sb.append("【该院校专业历史录取数据】\n");
        if (targetScores.isEmpty()) {
            sb.append("暂无。\n");
        } else {
            sb.append("| 年份 | 最低分 | 平均分 | 最高分 | 录取人数 |\n");
            for (AdmissionScore s : targetScores) {
                sb.append("| ").append(s.getYear()).append(" | ")
                        .append(s.getMinScore()).append(" | ")
                        .append(s.getAvgScore()).append(" | ")
                        .append(s.getMaxScore()).append(" | ")
                        .append(s.getEnrollmentCount() != null ? s.getEnrollmentCount() : "-").append(" |\n");
            }
        }

        // 备选院校数据（DB直查，同层次院校+其专业分数）
        sb.append("\n【同层次备选院校参考数据】\n");
        if (peerUniversities.isEmpty()) {
            sb.append("暂无相关数据。\n");
        } else {
            int shown = 0;
            for (University u : peerUniversities) {
                if (shown >= 15) break;
                List<Major> majors = majorRepo.findByUniversityId(u.getId());
                if (majors.isEmpty()) continue;
                for (Major m : majors) {
                    if (shown >= 15) break;
                    List<AdmissionScore> scores = scoreRepo
                            .findByUniversityIdAndMajorIdOrderByYearDesc(u.getId(), m.getId());
                    BigDecimal avgScore = null;
                    if (!scores.isEmpty()) avgScore = scores.get(0).getAvgScore();
                    sb.append("| ").append(u.getName()).append(" | ")
                            .append(m.getName()).append(" | ")
                            .append(u.getType() != null ? u.getType() : "-").append(" | ")
                            .append(u.getProvince() != null ? u.getProvince() : "-").append(" | ")
                            .append(avgScore != null ? String.format("%.1f", avgScore.doubleValue()) : "-")
                            .append(" |\n");
                    shown++;
                }
            }
        }
        return sb.toString();
    }

    // ================== LLM 调用 ==================

    private String callLLM(String context) throws Exception {
        String systemPrompt = """
            你是一位资深的考研志愿填报专家。请根据提供的院校历史录取数据，为用户分析志愿填报风险。

            严格按以下JSON格式返回（不要包含```json标记，只返回纯JSON）：
            {
              "riskLevel": "低风险",
              "probability": "75%",
              "analysis": "200-400字的详细分析：1)目标院校专业竞争态势 2)用户分数与历年数据对比 3)录取趋势判断 4)具体报考建议",
              "alternatives": [
                {"universityName": "院校名", "majorName": "专业名", "avgScore": 380.5, "reason": "推荐理由50字内"}
              ]
            }
            备选院校推荐3所，从提供的同层次备选院校数据中挑选，按录取概率从高到低排列。avgScore用数字类型。""";

        String userMsg = context + "\n请根据以上数据，分析我的志愿填报风险并给出建议。";

        if ("anthropic".equalsIgnoreCase(provider)) {
            return callAnthropic(systemPrompt, userMsg);
        } else {
            return callOpenAiCompatible(systemPrompt, userMsg);
        }
    }

    private String callOpenAiCompatible(String systemPrompt, String userMsg) throws Exception {
        String url = "deepseek".equalsIgnoreCase(provider)
                ? "https://api.deepseek.com/chat/completions"
                : "https://api.openai.com/v1/chat/completions";

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("model", model);
        body.put("max_tokens", 2048);
        body.put("temperature", 0.7);

        List<Map<String, String>> messages = new ArrayList<>();
        messages.add(Map.of("role", "system", "content", systemPrompt));
        messages.add(Map.of("role", "user", "content", userMsg));
        body.put("messages", messages);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey);

        ResponseEntity<Map> resp = restTemplate.exchange(
                url, HttpMethod.POST,
                new HttpEntity<>(body, headers), Map.class);

        Map<String, Object> respBody = resp.getBody();
        if (respBody == null) throw new RuntimeException("LLM返回为空");

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> choices = (List<Map<String, Object>>) respBody.get("choices");
        @SuppressWarnings("unchecked")
        Map<String, Object> message = (Map<String, Object>) choices.get(0).get("message");
        String text = (String) message.get("content");

        return extractJson(text);
    }

    private String callAnthropic(String systemPrompt, String userMsg) throws Exception {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("model", model);
        body.put("max_tokens", 2048);
        body.put("system", systemPrompt);

        List<Map<String, Object>> messages = new ArrayList<>();
        messages.add(Map.of("role", "user", "content", userMsg));
        body.put("messages", messages);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("x-api-key", apiKey);
        headers.set("anthropic-version", "2023-06-01");

        ResponseEntity<Map> resp = restTemplate.exchange(
                "https://api.anthropic.com/v1/messages", HttpMethod.POST,
                new HttpEntity<>(body, headers), Map.class);

        Map<String, Object> respBody = resp.getBody();
        if (respBody == null) throw new RuntimeException("LLM返回为空");

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> content = (List<Map<String, Object>>) respBody.get("content");
        String text = (String) content.get(0).get("text");

        return extractJson(text);
    }

    private String extractJson(String text) {
        String t = text.trim();
        if (t.contains("```json")) {
            t = t.substring(t.indexOf("```json") + 7, t.lastIndexOf("```"));
        } else if (t.contains("```")) {
            t = t.substring(t.indexOf("```") + 3, t.lastIndexOf("```"));
        }
        return t.trim();
    }

    // ================== 规则引擎兜底 ==================

    private VolunteerPredictResponse ruleBasedPredict(University targetUni, Major targetMajor,
                                                       Integer estimatedScore,
                                                       List<AdmissionScore> targetScores,
                                                       List<University> peerUniversities) {
        VolunteerPredictResponse result = new VolunteerPredictResponse();

        if (!targetScores.isEmpty()) {
            AdmissionScore latest = targetScores.get(0);
            BigDecimal avg = latest.getAvgScore() != null ? latest.getAvgScore() : latest.getMinScore();
            if (avg != null) {
                double diff = estimatedScore - avg.doubleValue();
                if (diff >= 15) { result.setRiskLevel("低风险"); result.setProbability("80%以上"); }
                else if (diff >= 0) { result.setRiskLevel("中风险"); result.setProbability("50%-80%"); }
                else if (diff >= -10) { result.setRiskLevel("高风险"); result.setProbability("20%-50%"); }
                else { result.setRiskLevel("极高风险"); result.setProbability("低于20%"); }

                result.setAnalysis(String.format(
                    "目标院校%s的%s专业近一年（%d年）录取平均分为%s分，你的预估分数为%d分，"
                    + "与平均分差距为%.1f分。近三年该专业录取分数呈%s趋势，竞争%s。建议%s。",
                    targetUni.getName(), targetMajor.getName(), latest.getYear(),
                    avg.toString(), estimatedScore, diff,
                    analyzeTrend(targetScores), analyzeCompetition(latest),
                    generateAdvice(diff, targetUni.getType())));
            }
        } else {
            result.setRiskLevel("数据不足");
            result.setProbability("无法预测");
            result.setAnalysis("该院校专业暂无历史录取数据，无法进行精确分析。建议参考同层次院校数据。");
        }

        // 从同层次院校中提取备选推荐
        List<Alternative> alternatives = new ArrayList<>();
        int count = 0;
        for (University u : peerUniversities) {
            if (count >= 3) break;
            List<Major> majors = majorRepo.findByUniversityId(u.getId());
            if (majors.isEmpty()) continue;
            Major m = majors.get(0);
            List<AdmissionScore> scores = scoreRepo
                    .findByUniversityIdAndMajorIdOrderByYearDesc(u.getId(), m.getId());

            Alternative alt = new Alternative();
            alt.setUniversityName(u.getName());
            alt.setMajorName(m.getName());
            BigDecimal avgScore = null;
            if (!scores.isEmpty() && scores.get(0).getAvgScore() != null) {
                avgScore = scores.get(0).getAvgScore();
            }
            alt.setAvgScore(avgScore);
            if (avgScore != null) {
                double diff = estimatedScore - avgScore.doubleValue();
                if (diff >= 10) alt.setReason("录取希望很大，分数优势明显");
                else if (diff >= 0) alt.setReason("分数接近，有较大录取可能");
                else if (diff >= -10) alt.setReason("可作冲刺目标，往年分数略高于预估分");
                else alt.setReason("可作保底选择，分数远超录取线");
            } else {
                alt.setReason("相关院校，建议进一步了解");
            }
            alternatives.add(alt);
            count++;
        }
        result.setAlternatives(alternatives);
        result.setRawDataSummary("规则引擎分析（" + targetScores.size()
                + "条精确数据 + " + peerUniversities.size() + "所备选院校）");
        return result;
    }

    private String analyzeTrend(List<AdmissionScore> scores) {
        if (scores.size() < 2) return "稳定";
        BigDecimal first = scores.get(scores.size() - 1).getAvgScore();
        BigDecimal last = scores.get(0).getAvgScore();
        if (first == null || last == null) return "稳定";
        double diff = last.doubleValue() - first.doubleValue();
        if (diff > 5) return "明显上升";
        if (diff > 1) return "小幅上升";
        if (diff < -5) return "明显下降";
        if (diff < -1) return "小幅下降";
        return "稳定";
    }

    private String analyzeCompetition(AdmissionScore latest) {
        Integer count = latest.getEnrollmentCount();
        if (count == null) return "未知";
        return count < 20 ? "非常激烈" : (count < 40 ? "较为激烈" : "相对适中");
    }

    private String generateAdvice(double diff, String type) {
        if (diff >= 15) return "你的分数有较大优势，可以考虑冲击更高层次的院校";
        if (diff >= 0) return "你的分数在录取范围内，建议同时准备1-2所备选院校以确保稳妥";
        if (diff >= -10) return "有一定风险，建议将精力更多放在备选院校，本院校可作为冲刺目标";
        return "差距较大，建议重点考虑备选院校，本院校录取概率偏低";
    }
}
