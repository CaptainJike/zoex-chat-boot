package com.zoex.chatboot.chat.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record SendMessageRequest(
        @NotNull(message = "sessionId不能为空") Long sessionId,
        @NotBlank(message = "modelCode不能为空") String modelCode,
        @NotBlank(message = "content不能为空") String content,
        Boolean stream
) {
}
