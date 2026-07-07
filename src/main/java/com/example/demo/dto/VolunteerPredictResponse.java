package com.example.demo.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class VolunteerPredictResponse {
    private String riskLevel;       // 高/中/低风险
    private String probability;     // 预估录取概率，如 "65%"
    private String analysis;        // 详细分析文本
    private List<Alternative> alternatives;
    private String rawDataSummary;  // RAG检索到的数据摘要

    @Data
    public static class Alternative {
        private String universityName;
        private String majorName;
        private BigDecimal avgScore;
        private String reason;
    }
}
