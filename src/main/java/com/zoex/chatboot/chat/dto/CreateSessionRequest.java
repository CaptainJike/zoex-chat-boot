package com.zoex.chatboot.chat.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateSessionRequest(
        @NotBlank(message = "title不能为空") String title,
        @NotBlank(message = "modelCode不能为空") String modelCode
) {
}
