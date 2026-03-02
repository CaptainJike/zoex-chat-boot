package com.zoex.chatboot.chat.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zoex.chatboot.chat.domain.ChatSession;
import com.zoex.chatboot.chat.entity.ChatSessionEntity;
import com.zoex.chatboot.chat.mapper.ChatSessionMapper;
import com.zoex.chatboot.chat.service.ChatSessionService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class ChatSessionServiceImpl implements ChatSessionService {

    private final ChatSessionMapper chatSessionMapper;

    public ChatSessionServiceImpl(ChatSessionMapper chatSessionMapper) {
        this.chatSessionMapper = chatSessionMapper;
    }

    @Override
    public ChatSession createSession(Long userId, String title, String modelCode) {
        ChatSessionEntity entity = new ChatSessionEntity();
        entity.setUserId(userId);
        entity.setTitle(title);
        entity.setModelCode(modelCode);
        entity.setStatus(1);
        entity.setCreatedAt(LocalDateTime.now());
        chatSessionMapper.insert(entity);
        return new ChatSession(entity.getId(), entity.getUserId(), entity.getTitle(), entity.getModelCode(), entity.getCreatedAt());
    }

    @Override
    public List<ChatSession> listMySessions(Long userId) {
        List<ChatSessionEntity> entities = chatSessionMapper.selectList(
                new LambdaQueryWrapper<ChatSessionEntity>()
                        .eq(ChatSessionEntity::getUserId, userId)
                        .eq(ChatSessionEntity::getStatus, 1)
                        .orderByDesc(ChatSessionEntity::getCreatedAt)
        );
        List<ChatSession> result = new ArrayList<>();
        for (ChatSessionEntity entity : entities) {
            result.add(new ChatSession(entity.getId(), entity.getUserId(), entity.getTitle(), entity.getModelCode(), entity.getCreatedAt()));
        }
        return result;
    }
}
