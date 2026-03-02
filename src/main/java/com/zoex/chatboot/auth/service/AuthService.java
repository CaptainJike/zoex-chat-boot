package com.zoex.chatboot.auth.service;

import com.zoex.chatboot.auth.dto.LoginResponse;

public interface AuthService {

    LoginResponse loginByPassword(String account, String password);
}
