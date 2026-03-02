package com.zoex.chatboot.chat.service;

import com.zoex.chatboot.chat.dto.SendMessageResponse;

public interface ChatGatewayService {

    SendMessageResponse ask(Long userId, Long sessionId, String modelCode, String content);
}
