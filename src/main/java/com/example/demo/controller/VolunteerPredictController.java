package com.example.demo.controller;

import com.example.demo.common.Result;
import com.example.demo.dto.VolunteerPredictRequest;
import com.example.demo.dto.VolunteerPredictResponse;
import com.example.demo.service.VolunteerPredictService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/volunteer-predict")
public class VolunteerPredictController {

    private final VolunteerPredictService predictService;

    public VolunteerPredictController(VolunteerPredictService predictService) {
        this.predictService = predictService;
    }

    @PostMapping
    public Result<?> predict(@RequestBody VolunteerPredictRequest request) {
        if (request.getUniversityId() == null) return Result.fail("请选择目标院校");
        if (request.getMajorId() == null) return Result.fail("请选择目标专业");
        if (request.getEstimatedScore() == null) return Result.fail("请输入预估分数");

        VolunteerPredictResponse result = predictService.predict(
                request.getUniversityId(), request.getMajorId(),
                request.getEstimatedScore(), request.getTargetYear());

        if (result == null) return Result.fail("未找到目标院校或专业信息");
        return Result.ok(result);
    }
}
