
package com.clover.backend.domain.user.dto;

import com.clover.backend.domain.user.entity.User;
import java.time.LocalDateTime;

public record UserResponse(
        Long id,
        String loginId,
        String email,
        String nickname,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getLoginId(),
                user.getEmail(),
                user.getNickname(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }
}

