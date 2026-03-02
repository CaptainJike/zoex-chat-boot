package com.zoex.chatboot.billing.service;

import com.zoex.chatboot.billing.dto.TokenQuotaResponse;

public interface TokenQuotaService {

    TokenQuotaResponse getMyQuota(Long userId);

    void validateAndConsume(Long userId, int consumeTokens);
}
