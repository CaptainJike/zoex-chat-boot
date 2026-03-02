package com.zoex.chatboot.billing.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zoex.chatboot.billing.dto.TokenQuotaResponse;
import com.zoex.chatboot.billing.entity.TokenAccountEntity;
import com.zoex.chatboot.billing.mapper.TokenAccountMapper;
import com.zoex.chatboot.billing.service.TokenQuotaService;
import com.zoex.chatboot.common.exception.BizException;
import com.zoex.chatboot.common.exception.ErrorCode;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class TokenQuotaServiceImpl implements TokenQuotaService {

    private static final int FREE_DAILY_LIMIT = 200000;

    private final TokenAccountMapper tokenAccountMapper;

    public TokenQuotaServiceImpl(TokenAccountMapper tokenAccountMapper) {
        this.tokenAccountMapper = tokenAccountMapper;
    }

    @Override
    public TokenQuotaResponse getMyQuota(Long userId) {
        TokenAccountEntity state = getOrInit(userId);
        String expireAt = LocalDateTime.now().toLocalDate().plusDays(1)
                .atStartOfDay()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        return new TokenQuotaResponse(state.getLevelCode(), state.getDailyLimit(), state.getUsedTokens(), state.getRemainTokens(), expireAt);
    }

    @Override
    public void validateAndConsume(Long userId, int consumeTokens) {
        TokenAccountEntity state = getOrInit(userId);
        if (state.getRemainTokens() < consumeTokens) {
            throw new BizException(ErrorCode.TOKEN_QUOTA_NOT_ENOUGH);
        }
        state.setUsedTokens(state.getUsedTokens() + consumeTokens);
        state.setRemainTokens(state.getRemainTokens() - consumeTokens);
        tokenAccountMapper.updateById(state);
    }

    private TokenAccountEntity getOrInit(Long userId) {
        LocalDate today = LocalDate.now();
        TokenAccountEntity state = tokenAccountMapper.selectOne(
                new LambdaQueryWrapper<TokenAccountEntity>()
                        .eq(TokenAccountEntity::getUserId, userId)
                        .eq(TokenAccountEntity::getBizDate, today)
                        .last("limit 1")
        );
        if (state != null) {
            return state;
        }

        TokenAccountEntity entity = new TokenAccountEntity();
        entity.setUserId(userId);
        entity.setBizDate(today);
        entity.setLevelCode("FREE");
        entity.setDailyLimit(FREE_DAILY_LIMIT);
        entity.setUsedTokens(0);
        entity.setRemainTokens(FREE_DAILY_LIMIT);
        tokenAccountMapper.insert(entity);
        return entity;
    }
}
