package com.example.demo.repository;

import com.example.demo.entity.DiscussionReply;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DiscussionReplyRepository extends JpaRepository<DiscussionReply, Long> {
    List<DiscussionReply> findByPostIdOrderByCreatedAtAsc(Long postId);
}
