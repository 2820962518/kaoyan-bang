package com.example.demo.repository;

import com.example.demo.entity.UserFavorite;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UserFavoriteRepository extends JpaRepository<UserFavorite, Long> {
    List<UserFavorite> findByUserId(Long userId);
    boolean existsByUserIdAndTargetTypeAndTargetId(Long userId, Integer targetType, Long targetId);
    void deleteByUserIdAndTargetTypeAndTargetId(Long userId, Integer targetType, Long targetId);
}
