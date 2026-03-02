package com.zoex.chatboot.auth.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.zoex.chatboot.auth.dto.LoginResponse;
import com.zoex.chatboot.auth.entity.UserAuthEntity;
import com.zoex.chatboot.auth.mapper.UserAuthMapper;
import com.zoex.chatboot.auth.service.AuthService;
import com.zoex.chatboot.common.exception.BizException;
import com.zoex.chatboot.common.exception.ErrorCode;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserAuthMapper userAuthMapper;

    public AuthServiceImpl(UserAuthMapper userAuthMapper) {
        this.userAuthMapper = userAuthMapper;
    }

    @Override
    public LoginResponse loginByPassword(String account, String password) {
        UserAuthEntity userAuth = userAuthMapper.selectOne(
                Wrappers.<UserAuthEntity>lambdaQuery()
                        .eq(UserAuthEntity::getAuthType, "PASSWORD")
                        .eq(UserAuthEntity::getIdentifier, account)
                        .last("limit 1")
        );
        if (userAuth == null) {
            throw new BizException(ErrorCode.ACCOUNT_OR_PASSWORD_ERROR);
        }

        if (!password.equals(userAuth.getCredential())) {
            throw new BizException(ErrorCode.ACCOUNT_OR_PASSWORD_ERROR);
        }

        StpUtil.login(userAuth.getUserId());
        return new LoginResponse(StpUtil.getTokenValue(), StpUtil.getTokenName(), StpUtil.getTokenTimeout());
    }
}
