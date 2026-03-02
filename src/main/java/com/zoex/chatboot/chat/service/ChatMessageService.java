package com.zoex.chatboot.chat.service;

import com.zoex.chatboot.chat.dto.SendMessageResponse;

public interface ChatMessageService {

    SendMessageResponse sendMessage(Long userId, Long sessionId, String modelCode, String content, Boolean stream);
}
