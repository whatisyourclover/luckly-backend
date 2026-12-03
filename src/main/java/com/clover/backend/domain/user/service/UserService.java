
package com.clover.backend.domain.user.service;

import com.clover.backend.domain.user.dto.UserResponse;
import com.clover.backend.domain.user.dto.UserUpdateRequest;
import com.clover.backend.domain.user.entity.User;
import com.clover.backend.domain.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    // 1. 마이페이지 조회
    @Transactional(readOnly = true)
    public UserResponse getMyPage(Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "사용자를 찾을 수 없습니다."
                        )
                );

        return UserResponse.from(user);
    }

    // 2. 마이페이지 수정
    @Transactional
    public UserResponse updateMyPage(
            Long userId,
            UserUpdateRequest request
    ) {
        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "사용자를 찾을 수 없습니다."
                        )
                );

        // 이메일 변경
        if (request.email() != null
                && !request.email().equals(user.getEmail())) {

            if (userRepository.existsByEmail(request.email())) {
                throw new IllegalArgumentException(
                        "이미 사용 중인 이메일입니다."
                );
            }

            user.updateEmail(request.email());
        }

        // 닉네임 변경
        if (request.nickname() != null) {
            user.updateNickname(request.nickname());
        }

        userRepository.flush();

        return UserResponse.from(user);
    }

    // 3. 회원 탈퇴
    @Transactional
    public void deleteMyAccount(Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "사용자를 찾을 수 없습니다."
                        )
                );

        userRepository.delete(user);
    }
}
