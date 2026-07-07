package com.example.demo.repository;

import com.example.demo.entity.Article;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ArticleRepository extends JpaRepository<Article, Long> {
    Page<Article> findByStatus(Integer status, Pageable pageable);
    Page<Article> findByUserId(Long userId, Pageable pageable);
    Page<Article> findByStatusIn(List<Integer> statuses, Pageable pageable);
}
