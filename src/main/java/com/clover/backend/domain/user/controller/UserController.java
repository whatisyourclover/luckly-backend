
package com.clover.backend.domain.user.controller;

import com.clover.backend.domain.user.dto.UserResponse;
import com.clover.backend.domain.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "USER", description = "마이페이지 및 회원 정보 관리 API")
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @Operation(
            summary = "마이페이지 조회",
            description = "사용자의 회원 정보를 조회합니다."
    )
    @GetMapping("/me")
    public ResponseEntity<UserResponse> getMyPage(
            @RequestParam Long userId
    ) {
        UserResponse response = userService.getMyPage(userId);

        return ResponseEntity.ok(response);
    }
}
