
package com.clover.backend.domain.user.controller;

import com.clover.backend.domain.user.dto.UserResponse;
import com.clover.backend.domain.user.dto.UserUpdateRequest;
import com.clover.backend.domain.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(
        name = "USER",
        description = "마이페이지 및 회원 정보 관리 API"
)
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    // 1. 마이페이지 조회
    @Operation(
            summary = "마이페이지 조회",
            description = "사용자의 회원 정보를 조회합니다."
    )
    @ApiResponse(responseCode = "200", description = "조회 성공")
    @GetMapping("/me")
    public ResponseEntity<UserResponse> getMyPage(
            @RequestParam Long userId
    ) {
        return ResponseEntity.ok(
                userService.getMyPage(userId)
        );
    }

    // 2. 마이페이지 수정
    @Operation(
            summary = "마이페이지 수정",
            description = "사용자의 이메일과 닉네임을 수정합니다."
    )
    @ApiResponse(responseCode = "200", description = "수정 성공")
    @PatchMapping("/me")
    public ResponseEntity<UserResponse> updateMyPage(
            @RequestParam Long userId,
            @Valid @RequestBody UserUpdateRequest request
    ) {
        return ResponseEntity.ok(
                userService.updateMyPage(userId, request)
        );
    }

    // 3. 회원 탈퇴
    @Operation(
            summary = "회원 탈퇴",
            description = "사용자 계정을 삭제합니다."
    )
    @ApiResponse(responseCode = "204", description = "회원 탈퇴 성공")
    @DeleteMapping("/me")
    public ResponseEntity<Void> deleteMyAccount(
            @RequestParam Long userId
    ) {
        userService.deleteMyAccount(userId);

        return ResponseEntity.noContent().build();
    }
}
