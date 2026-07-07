package com.example.demo.service;

import com.example.demo.entity.*;
import com.example.demo.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class InteractionService {

    private final UserLikeRepository likeRepository;
    private final UserFavoriteRepository favoriteRepository;
    private final ArticleRepository articleRepository;
    private final DiscussionPostRepository postRepository;

    public InteractionService(UserLikeRepository likeRepository,
                              UserFavoriteRepository favoriteRepository,
                              ArticleRepository articleRepository,
                              DiscussionPostRepository postRepository) {
        this.likeRepository = likeRepository;
        this.favoriteRepository = favoriteRepository;
        this.articleRepository = articleRepository;
        this.postRepository = postRepository;
    }

    @Transactional
    public boolean toggleLike(Long userId, Integer targetType, Long targetId) {
        if (likeRepository.existsByUserIdAndTargetTypeAndTargetId(userId, targetType, targetId)) {
            likeRepository.deleteByUserIdAndTargetTypeAndTargetId(userId, targetType, targetId);
            updateLikeCount(targetType, targetId, -1);
            return false; // 取消点赞
        } else {
            UserLike like = new UserLike();
            like.setUserId(userId);
            like.setTargetType(targetType);
            like.setTargetId(targetId);
            likeRepository.save(like);
            updateLikeCount(targetType, targetId, 1);
            return true; // 点赞成功
        }
    }

    private void updateLikeCount(Integer targetType, Long targetId, int delta) {
        if (targetType == 0) {
            articleRepository.findById(targetId).ifPresent(a -> {
                a.setLikeCount(a.getLikeCount() + delta);
                articleRepository.save(a);
            });
        } else if (targetType == 2) {
            postRepository.findById(targetId).ifPresent(p -> {
                p.setLikeCount(p.getLikeCount() + delta);
                postRepository.save(p);
            });
        }
    }

    public boolean isLiked(Long userId, Integer targetType, Long targetId) {
        return likeRepository.existsByUserIdAndTargetTypeAndTargetId(userId, targetType, targetId);
    }

    @Transactional
    public boolean toggleFavorite(Long userId, Integer targetType, Long targetId) {
        if (favoriteRepository.existsByUserIdAndTargetTypeAndTargetId(userId, targetType, targetId)) {
            favoriteRepository.deleteByUserIdAndTargetTypeAndTargetId(userId, targetType, targetId);
            return false;
        } else {
            UserFavorite fav = new UserFavorite();
            fav.setUserId(userId);
            fav.setTargetType(targetType);
            fav.setTargetId(targetId);
            favoriteRepository.save(fav);
            return true;
        }
    }

    public List<UserFavorite> getFavorites(Long userId) {
        return favoriteRepository.findByUserId(userId);
    }
}
