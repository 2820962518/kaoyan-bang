package com.example.demo.repository;

import com.example.demo.entity.DiscussionPost;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DiscussionPostRepository extends JpaRepository<DiscussionPost, Long> {
    Page<DiscussionPost> findByStatus(Integer status, Pageable pageable);
    Page<DiscussionPost> findByUserId(Long userId, Pageable pageable);
}
