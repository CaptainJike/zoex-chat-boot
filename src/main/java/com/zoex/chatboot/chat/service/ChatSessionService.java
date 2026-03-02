package com.zoex.chatboot.chat.service;

import com.zoex.chatboot.chat.domain.ChatSession;

import java.util.List;

public interface ChatSessionService {

    ChatSession createSession(Long userId, String title, String modelCode);

    List<ChatSession> listMySessions(Long userId);
}
