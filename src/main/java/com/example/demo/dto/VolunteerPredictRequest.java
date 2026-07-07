package com.example.demo.dto;

import lombok.Data;

@Data
public class VolunteerPredictRequest {
    private Long universityId;
    private Long majorId;
    private Integer estimatedScore;
    private Integer targetYear;
}
