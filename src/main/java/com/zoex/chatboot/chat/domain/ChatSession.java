package com.zoex.chatboot.chat.domain;

import java.time.LocalDateTime;

public record ChatSession(Long id, Long userId, String title, String modelCode, LocalDateTime createdAt) {
}
