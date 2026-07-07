package com.example.demo.controller;

import com.example.demo.common.Result;
import com.example.demo.entity.Article;
import com.example.demo.entity.ArticleComment;
import com.example.demo.service.ArticleService;
import org.springframework.data.domain.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/articles")
public class ArticleController {

    private final ArticleService articleService;

    public ArticleController(ArticleService articleService) {
        this.articleService = articleService;
    }

    @GetMapping
    public Result<?> list(@RequestParam(defaultValue = "0") int page,
                          @RequestParam(defaultValue = "10") int size) {
        Page<Article> articles = articleService.listPublished(PageRequest.of(page, size, Sort.by("createdAt").descending()));
        return Result.ok(articles);
    }

    @GetMapping("/{id}")
    public Result<?> detail(@PathVariable Long id) {
        Article article = articleService.getById(id);
        if (article == null) return Result.fail("文章不存在");
        return Result.ok(article);
    }

    @PostMapping
    public Result<?> create(@RequestBody Article article) {
        return Result.ok(articleService.create(article));
    }

    @GetMapping("/user/{userId}")
    public Result<?> listByUser(@PathVariable Long userId,
                                 @RequestParam(defaultValue = "0") int page,
                                 @RequestParam(defaultValue = "10") int size) {
        Page<Article> articles = articleService.listByUser(userId,
                PageRequest.of(page, size, Sort.by("createdAt").descending()));
        return Result.ok(articles);
    }

    // --- 评论 ---
    @GetMapping("/{id}/comments")
    public Result<?> comments(@PathVariable Long id) {
        return Result.ok(articleService.getComments(id));
    }

    @PostMapping("/{id}/comments")
    public Result<?> addComment(@PathVariable Long id, @RequestBody ArticleComment comment) {
        comment.setArticleId(id);
        return Result.ok(articleService.addComment(comment));
    }
}
