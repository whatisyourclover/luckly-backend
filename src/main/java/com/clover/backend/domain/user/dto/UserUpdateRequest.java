
package com.clover.backend.domain.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

public record UserUpdateRequest(

        @Email(message = "올바른 이메일 형식이어야 합니다.")
        String email,

        @Size(min = 2, max = 20,
                message = "닉네임은 2자 이상 20자 이하여야 합니다.")
        String nickname

) {
}
