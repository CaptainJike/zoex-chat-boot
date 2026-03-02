package com.zoex.chatboot.chat.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.stp.StpUtil;
import com.zoex.chatboot.chat.domain.ChatSession;
import com.zoex.chatboot.chat.dto.CreateSessionRequest;
import com.zoex.chatboot.chat.dto.CreateSessionResponse;
import com.zoex.chatboot.chat.dto.SendMessageRequest;
import com.zoex.chatboot.chat.dto.SendMessageResponse;
import com.zoex.chatboot.chat.service.ChatMessageService;
import com.zoex.chatboot.chat.service.ChatSessionService;
import com.zoex.chatboot.common.model.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final ChatSessionService chatSessionService;
    private final ChatMessageService chatMessageService;

    public ChatController(ChatSessionService chatSessionService, ChatMessageService chatMessageService) {
        this.chatSessionService = chatSessionService;
        this.chatMessageService = chatMessageService;
    }

    @SaCheckLogin
    @PostMapping("/session/create")
    public ApiResponse<CreateSessionResponse> createSession(@Valid @RequestBody CreateSessionRequest request) {
        Long userId = StpUtil.getLoginIdAsLong();
        ChatSession session = chatSessionService.createSession(userId, request.title(), request.modelCode());
        return ApiResponse.success(new CreateSessionResponse(session.id()));
    }

    @SaCheckLogin
    @GetMapping("/session/list")
    public ApiResponse<List<ChatSession>> listSessions() {
        Long userId = StpUtil.getLoginIdAsLong();
        return ApiResponse.success(chatSessionService.listMySessions(userId));
    }

    @SaCheckLogin
    @PostMapping("/message/send")
    public ApiResponse<SendMessageResponse> sendMessage(@Valid @RequestBody SendMessageRequest request) {
        Long userId = StpUtil.getLoginIdAsLong();
        SendMessageResponse response = chatMessageService.sendMessage(
                userId,
                request.sessionId(),
                request.modelCode(),
                request.content(),
                request.stream()
        );
        return ApiResponse.success(response);
    }
}
