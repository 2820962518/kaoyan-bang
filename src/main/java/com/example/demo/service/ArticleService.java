package com.example.demo.service;

import com.example.demo.entity.*;
import com.example.demo.repository.*;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class ArticleService {

    private final ArticleRepository articleRepository;
    private final ArticleCommentRepository commentRepository;

    public ArticleService(ArticleRepository articleRepository,
                          ArticleCommentRepository commentRepository) {
        this.articleRepository = articleRepository;
        this.commentRepository = commentRepository;
    }

    public Article create(Article article) {
        article.setStatus(1); // 待审核
        article.setViewCount(0);
        article.setLikeCount(0);
        article.setCommentCount(0);
        return articleRepository.save(article);
    }

    public Page<Article> listPublished(Pageable pageable) {
        return articleRepository.findByStatus(2, pageable);
    }

    public Article getById(Long id) {
        Article article = articleRepository.findById(id).orElse(null);
        if (article != null) {
            article.setViewCount(article.getViewCount() + 1);
            articleRepository.save(article);
        }
        return article;
    }

    public Page<Article> listByUser(Long userId, Pageable pageable) {
        return articleRepository.findByUserId(userId, pageable);
    }

    // --- 管理员 ---
    public Page<Article> listAll(Pageable pageable) {
return articleRepository.findByStatusIn(
                Arrays.asList(1, 2, 3), pageable);
    }

    public Article review(Long id, Integer status, String comment, Long reviewerId) {
        Article article = articleRepository.findById(id).orElse(null);
        if (article == null) return null;
        article.setStatus(status);
        article.setReviewComment(comment);
        article.setReviewerId(reviewerId);
        article.setReviewedAt(java.time.LocalDateTime.now());
        return articleRepository.save(article);
    }

    // --- 评论 ---
    public List<ArticleComment> getComments(Long articleId) {
        return commentRepository.findByArticleIdOrderByCreatedAtAsc(articleId);
    }

    public ArticleComment addComment(ArticleComment comment) {
        comment.setLikeCount(0);
        ArticleComment saved = commentRepository.save(comment);
        Article article = articleRepository.findById(comment.getArticleId()).orElse(null);
        if (article != null) {
            article.setCommentCount(article.getCommentCount() + 1);
            articleRepository.save(article);
        }
        return saved;
    }
}
