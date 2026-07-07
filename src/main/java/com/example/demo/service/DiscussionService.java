package com.example.demo.service;

import com.example.demo.entity.*;
import com.example.demo.repository.*;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DiscussionService {

    private final DiscussionPostRepository postRepository;
    private final DiscussionReplyRepository replyRepository;

    public DiscussionService(DiscussionPostRepository postRepository,
                             DiscussionReplyRepository replyRepository) {
        this.postRepository = postRepository;
        this.replyRepository = replyRepository;
    }

    public DiscussionPost createPost(DiscussionPost post) {
        post.setIsPinned(0);
        post.setViewCount(0);
        post.setReplyCount(0);
        post.setLikeCount(0);
        post.setStatus(0);
        return postRepository.save(post);
    }

    public Page<DiscussionPost> listPosts(Pageable pageable) {
        return postRepository.findByStatus(0, pageable);
    }

    public DiscussionPost getPost(Long id) {
        DiscussionPost post = postRepository.findById(id).orElse(null);
        if (post != null) {
            post.setViewCount(post.getViewCount() + 1);
            postRepository.save(post);
        }
        return post;
    }

    public void hidePost(Long id) {
        DiscussionPost post = postRepository.findById(id).orElse(null);
        if (post != null) {
            post.setStatus(1);
            postRepository.save(post);
        }
    }

    // --- 回复 ---
    public List<DiscussionReply> getReplies(Long postId) {
        return replyRepository.findByPostIdOrderByCreatedAtAsc(postId);
    }

    public DiscussionReply addReply(DiscussionReply reply) {
        reply.setLikeCount(0);
        DiscussionReply saved = replyRepository.save(reply);
        DiscussionPost post = postRepository.findById(reply.getPostId()).orElse(null);
        if (post != null) {
            post.setReplyCount(post.getReplyCount() + 1);
            postRepository.save(post);
        }
        return saved;
    }
}
