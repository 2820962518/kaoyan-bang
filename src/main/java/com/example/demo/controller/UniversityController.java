package com.example.demo.controller;

import com.example.demo.common.Result;
import com.example.demo.entity.*;
import com.example.demo.service.UniversityService;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/universities")
public class UniversityController {

    private final UniversityService universityService;

    public UniversityController(UniversityService universityService) {
        this.universityService = universityService;
    }

    @GetMapping
    public Result<?> list() {
        return Result.ok(universityService.listAll());
    }

    @GetMapping("/{id}")
    public Result<?> detail(@PathVariable Long id) {
        University uni = universityService.getById(id);
        if (uni == null) return Result.fail("院校不存在");
        return Result.ok(uni);
    }

    @GetMapping("/search")
    public Result<?> search(@RequestParam String keyword) {
        return Result.ok(universityService.search(keyword));
    }

    @GetMapping("/{id}/majors")
    public Result<?> majors(@PathVariable Long id) {
        return Result.ok(universityService.getMajors(id));
    }

    @GetMapping("/{id}/scores")
    public Result<?> scores(@PathVariable Long id,
                            @RequestParam(required = false) Long majorId) {
        return Result.ok(universityService.getScores(id, majorId));
    }

    /**
     * 分数匹配：根据目标分数和专业，推荐合适的院校
     */
    @PostMapping("/score-match")
    public Result<?> scoreMatch(@RequestBody Map<String, Object> body) {
        Integer targetScore = (Integer) body.get("targetScore");
        String majorKeyword = (String) body.get("majorKeyword");
        if (targetScore == null) return Result.fail("请输入目标分数");
        return Result.ok(universityService.matchScore(targetScore, majorKeyword));
    }
}
