package com.zoex.chatboot.billing.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.stp.StpUtil;
import com.zoex.chatboot.billing.dto.TokenQuotaResponse;
import com.zoex.chatboot.billing.service.TokenQuotaService;
import com.zoex.chatboot.common.model.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/token")
public class TokenController {

    private final TokenQuotaService tokenQuotaService;

    public TokenController(TokenQuotaService tokenQuotaService) {
        this.tokenQuotaService = tokenQuotaService;
    }

    @SaCheckLogin
    @GetMapping("/quota")
    public ApiResponse<TokenQuotaResponse> getMyQuota() {
        Long userId = StpUtil.getLoginIdAsLong();
        return ApiResponse.success(tokenQuotaService.getMyQuota(userId));
    }
}
