package com.zoex.chatboot.auth.dto;

public record LoginResponse(String token, String tokenName, long expiresIn) {
}
