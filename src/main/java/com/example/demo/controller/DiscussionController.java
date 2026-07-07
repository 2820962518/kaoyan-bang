package com.example.demo.controller;

import com.example.demo.common.Result;
import com.example.demo.entity.DiscussionPost;
import com.example.demo.entity.DiscussionReply;
import com.example.demo.service.DiscussionService;
import org.springframework.data.domain.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/discussions")
public class DiscussionController {

    private final DiscussionService discussionService;

    public DiscussionController(DiscussionService discussionService) {
        this.discussionService = discussionService;
    }

    @GetMapping
    public Result<?> list(@RequestParam(defaultValue = "0") int page,
                          @RequestParam(defaultValue = "10") int size) {
        Page<DiscussionPost> posts = discussionService.listPosts(
                PageRequest.of(page, size, Sort.by("isPinned").descending().and(Sort.by("createdAt").descending())));
        return Result.ok(posts);
    }

    @GetMapping("/{id}")
    public Result<?> detail(@PathVariable Long id) {
        DiscussionPost post = discussionService.getPost(id);
        if (post == null) return Result.fail("帖子不存在");
        return Result.ok(post);
    }

    @PostMapping
    public Result<?> create(@RequestBody DiscussionPost post) {
        return Result.ok(discussionService.createPost(post));
    }

    @GetMapping("/{id}/replies")
    public Result<?> replies(@PathVariable Long id) {
        return Result.ok(discussionService.getReplies(id));
    }

    @PostMapping("/{id}/replies")
    public Result<?> addReply(@PathVariable Long id, @RequestBody DiscussionReply reply) {
        reply.setPostId(id);
        return Result.ok(discussionService.addReply(reply));
    }
}
