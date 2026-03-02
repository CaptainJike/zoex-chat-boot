package com.zoex.chatboot.auth.controller;

import com.zoex.chatboot.auth.dto.LoginResponse;
import com.zoex.chatboot.auth.dto.PasswordLoginRequest;
import com.zoex.chatboot.auth.service.AuthService;
import com.zoex.chatboot.common.model.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login/password")
    public ApiResponse<LoginResponse> loginByPassword(@Valid @RequestBody PasswordLoginRequest request) {
        LoginResponse response = authService.loginByPassword(request.account(), request.password());
        return ApiResponse.success(response);
    }
}
