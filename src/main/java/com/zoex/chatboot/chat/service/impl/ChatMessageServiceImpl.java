package com.zoex.chatboot.chat.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zoex.chatboot.billing.service.TokenQuotaService;
import com.zoex.chatboot.chat.dto.SendMessageResponse;
import com.zoex.chatboot.chat.entity.ChatMessageEntity;
import com.zoex.chatboot.chat.entity.ChatSessionEntity;
import com.zoex.chatboot.chat.mapper.ChatMessageMapper;
import com.zoex.chatboot.chat.mapper.ChatSessionMapper;
import com.zoex.chatboot.chat.service.ChatGatewayService;
import com.zoex.chatboot.chat.service.ChatMessageService;
import com.zoex.chatboot.common.exception.BizException;
import com.zoex.chatboot.common.exception.ErrorCode;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class ChatMessageServiceImpl implements ChatMessageService {

    private final ChatSessionMapper chatSessionMapper;
    private final ChatMessageMapper chatMessageMapper;
    private final ChatGatewayService chatGatewayService;
    private final TokenQuotaService tokenQuotaService;

    public ChatMessageServiceImpl(ChatSessionMapper chatSessionMapper,
                                  ChatMessageMapper chatMessageMapper,
                                  ChatGatewayService chatGatewayService,
                                  TokenQuotaService tokenQuotaService) {
        this.chatSessionMapper = chatSessionMapper;
        this.chatMessageMapper = chatMessageMapper;
        this.chatGatewayService = chatGatewayService;
        this.tokenQuotaService = tokenQuotaService;
    }

    @Override
    public SendMessageResponse sendMessage(Long userId, Long sessionId, String modelCode, String content, Boolean stream) {
        ChatSessionEntity session = chatSessionMapper.selectOne(
                new LambdaQueryWrapper<ChatSessionEntity>()
                        .eq(ChatSessionEntity::getId, sessionId)
                        .eq(ChatSessionEntity::getStatus, 1)
                        .last("limit 1")
        );
        if (session == null) {
            throw new BizException(ErrorCode.PARAM_ERROR.getCode(), "会话不存在");
        }
        if (!session.getUserId().equals(userId)) {
            throw new BizException(ErrorCode.NO_PERMISSION);
        }

        ChatMessageEntity userMessage = new ChatMessageEntity();
        userMessage.setSessionId(sessionId);
        userMessage.setUserId(userId);
        userMessage.setRole("user");
        userMessage.setContent(content);
        userMessage.setModelCode(modelCode);
        userMessage.setPromptTokens(0);
        userMessage.setCompletionTokens(0);
        userMessage.setTotalTokens(0);
        userMessage.setCreatedAt(LocalDateTime.now());
        chatMessageMapper.insert(userMessage);

        SendMessageResponse response = chatGatewayService.ask(userId, sessionId, modelCode, content);
        int totalTokens = response.usage().totalTokens();
        tokenQuotaService.validateAndConsume(userId, totalTokens);

        ChatMessageEntity assistantMessage = new ChatMessageEntity();
        assistantMessage.setSessionId(sessionId);
        assistantMessage.setUserId(userId);
        assistantMessage.setRole("assistant");
        assistantMessage.setContent(response.reply());
        assistantMessage.setModelCode(modelCode);
        assistantMessage.setPromptTokens(response.usage().promptTokens());
        assistantMessage.setCompletionTokens(response.usage().completionTokens());
        assistantMessage.setTotalTokens(totalTokens);
        assistantMessage.setCreatedAt(LocalDateTime.now());
        chatMessageMapper.insert(assistantMessage);

        return response;
    }
}
