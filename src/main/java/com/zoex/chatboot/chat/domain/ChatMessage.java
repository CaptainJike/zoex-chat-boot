package com.zoex.chatboot.chat.domain;

import java.time.LocalDateTime;

public record ChatMessage(Long id,
                          Long sessionId,
                          Long userId,
                          String role,
                          String content,
                          String modelCode,
                          int promptTokens,
                          int completionTokens,
                          int totalTokens,
                          LocalDateTime createdAt) {
}
