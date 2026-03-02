package com.zoex.chatboot.auth.dto;

import jakarta.validation.constraints.NotBlank;

public record PasswordLoginRequest(
        @NotBlank(message = "account不能为空") String account,
        @NotBlank(message = "password不能为空") String password
) {
}
