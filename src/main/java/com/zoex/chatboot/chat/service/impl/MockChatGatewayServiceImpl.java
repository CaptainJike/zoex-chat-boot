package com.zoex.chatboot.chat.service.impl;

import com.zoex.chatboot.chat.dto.SendMessageResponse;
import com.zoex.chatboot.chat.service.ChatGatewayService;
import org.springframework.stereotype.Service;

@Service
public class MockChatGatewayServiceImpl implements ChatGatewayService {

    @Override
    public SendMessageResponse ask(Long userId, Long sessionId, String modelCode, String content) {
        int promptTokens = Math.max(1, content.length() / 2);
        int completionTokens = 48;
        int totalTokens = promptTokens + completionTokens;
        String reply = "[" + modelCode + "] 你刚刚说：" + content;
        return new SendMessageResponse(reply, new SendMessageResponse.Usage(promptTokens, completionTokens, totalTokens));
    }
}
