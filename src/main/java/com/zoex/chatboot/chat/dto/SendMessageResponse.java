package com.zoex.chatboot.chat.dto;

public record SendMessageResponse(String reply, Usage usage) {

    public record Usage(int promptTokens, int completionTokens, int totalTokens) {
    }
}
