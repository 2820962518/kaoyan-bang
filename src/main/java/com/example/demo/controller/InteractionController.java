package com.example.demo.controller;

import com.example.demo.common.Result;
import com.example.demo.service.InteractionService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class InteractionController {

    private final InteractionService interactionService;

    public InteractionController(InteractionService interactionService) {
        this.interactionService = interactionService;
    }

    @PostMapping("/like/toggle")
    public Result<?> toggleLike(@RequestBody Map<String, Object> body) {
        Long userId = toLong(body.get("userId"));
        Integer targetType = (Integer) body.get("targetType");
        Long targetId = toLong(body.get("targetId"));
        boolean liked = interactionService.toggleLike(userId, targetType, targetId);
        return Result.ok(Map.of("liked", liked));
    }

    @GetMapping("/like/check")
    public Result<?> checkLike(@RequestParam Long userId,
                               @RequestParam Integer targetType,
                               @RequestParam Long targetId) {
        return Result.ok(Map.of("liked", interactionService.isLiked(userId, targetType, targetId)));
    }

    @PostMapping("/favorite/toggle")
    public Result<?> toggleFavorite(@RequestBody Map<String, Object> body) {
        Long userId = toLong(body.get("userId"));
        Integer targetType = (Integer) body.get("targetType");
        Long targetId = toLong(body.get("targetId"));
        boolean fav = interactionService.toggleFavorite(userId, targetType, targetId);
        return Result.ok(Map.of("favorited", fav));
    }

    @GetMapping("/favorites")
    public Result<?> favorites(@RequestParam Long userId) {
        return Result.ok(interactionService.getFavorites(userId));
    }

    private Long toLong(Object obj) {
        if (obj instanceof Integer) return ((Integer) obj).longValue();
        return (Long) obj;
    }
}
