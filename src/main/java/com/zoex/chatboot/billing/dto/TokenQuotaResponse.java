package com.zoex.chatboot.billing.dto;

public record TokenQuotaResponse(
        String level,
        int dailyLimit,
        int dailyUsed,
        int dailyRemain,
        String expireAt
) {
}
