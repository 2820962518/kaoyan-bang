package com.example.demo.controller;

import com.example.demo.common.Result;
import com.example.demo.entity.*;
import com.example.demo.service.*;
import org.springframework.data.domain.*;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;
    private final ArticleService articleService;
    private final UniversityService universityService;
    private final DiscussionService discussionService;

    public AdminController(AdminService adminService, ArticleService articleService,
                           UniversityService universityService, DiscussionService discussionService) {
        this.adminService = adminService;
        this.articleService = articleService;
        this.universityService = universityService;
        this.discussionService = discussionService;
    }

    // ================== 用户管理 ==================

    @GetMapping("/users")
    public Result<?> listUsers(@RequestParam(defaultValue = "0") int page,
                               @RequestParam(defaultValue = "10") int size) {
        return Result.ok(adminService.listUsers(PageRequest.of(page, size)));
    }

    @PutMapping("/users/{id}")
    public Result<?> updateUser(@PathVariable Long id, @RequestBody SysUser user) {
        SysUser updated = adminService.updateUser(id, user);
        if (updated == null) {
            return Result.fail("用户不存在");
        }
        return Result.ok(updated);
    }

    @PutMapping("/users/{id}/status")
    public Result<?> updateStatus(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        Integer status = body.get("status");
        SysUser updated = adminService.updateStatus(id, status);
        if (updated == null) {
            return Result.fail("用户不存在");
        }
        return Result.ok(updated);
    }

    // ================== 文章管理 ==================

    @GetMapping("/articles")
    public Result<?> listArticles(@RequestParam(defaultValue = "0") int page,
                                  @RequestParam(defaultValue = "10") int size) {
        return Result.ok(articleService.listAll(PageRequest.of(page, size)));
    }

    @PutMapping("/articles/{id}/review")
    public Result<?> reviewArticle(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        Integer status = (Integer) body.get("status");
        String comment = (String) body.get("reviewComment");
        Long reviewerId = toLong(body.get("reviewerId"));
        Article reviewed = articleService.review(id, status, comment, reviewerId);
        if (reviewed == null) {
            return Result.fail("文章不存在");
        }
        return Result.ok(reviewed);
    }

    // ================== 院校管理 ==================

    @PostMapping("/universities")
    public Result<?> addUniversity(@RequestBody University university) {
        return Result.ok(universityService.create(university));
    }

    @PutMapping("/universities/{id}")
    public Result<?> updateUniversity(@PathVariable Long id, @RequestBody University university) {
        return Result.ok(universityService.update(id, university));
    }

    @DeleteMapping("/universities/{id}")
    public Result<?> deleteUniversity(@PathVariable Long id) {
        universityService.delete(id);
        return Result.ok();
    }

    @PostMapping("/universities/{id}/majors")
    public Result<?> addMajor(@PathVariable Long id, @RequestBody Major major) {
        major.setUniversityId(id);
        return Result.ok(universityService.addMajor(major));
    }

    @DeleteMapping("/majors/{id}")
    public Result<?> deleteMajor(@PathVariable Long id) {
        universityService.deleteMajor(id);
        return Result.ok();
    }

    @PostMapping("/universities/{id}/scores")
    public Result<?> addScore(@PathVariable Long id, @RequestBody AdmissionScore score) {
        score.setUniversityId(id);
        return Result.ok(universityService.addScore(score));
    }

    @DeleteMapping("/scores/{id}")
    public Result<?> deleteScore(@PathVariable Long id) {
        universityService.deleteScore(id);
        return Result.ok();
    }

    // ================== 讨论管理 ==================

    @PutMapping("/discussions/{id}/hide")
    public Result<?> hideDiscussion(@PathVariable Long id) {
        discussionService.hidePost(id);
        return Result.ok();
    }

    private Long toLong(Object obj) {
        if (obj instanceof Integer) {
            return ((Integer) obj).longValue();
        }
        return (Long) obj;
    }
}
