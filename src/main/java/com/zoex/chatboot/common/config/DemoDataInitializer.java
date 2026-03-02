package com.zoex.chatboot.common.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zoex.chatboot.auth.entity.UserAuthEntity;
import com.zoex.chatboot.auth.mapper.UserAuthMapper;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class DemoDataInitializer implements CommandLineRunner {

    private final UserAuthMapper userAuthMapper;

    public DemoDataInitializer(UserAuthMapper userAuthMapper) {
        this.userAuthMapper = userAuthMapper;
    }

    @Override
    public void run(String... args) {
        Long count = userAuthMapper.selectCount(
                new LambdaQueryWrapper<UserAuthEntity>()
                        .eq(UserAuthEntity::getAuthType, "PASSWORD")
                        .eq(UserAuthEntity::getIdentifier, "demo_user")
        );
        if (count != null && count > 0) {
            return;
        }

        UserAuthEntity entity = new UserAuthEntity();
        entity.setUserId(10001L);
        entity.setAuthType("PASSWORD");
        entity.setIdentifier("demo_user");
        entity.setCredential("123456Ab!");
        entity.setCreatedAt(LocalDateTime.now());
        userAuthMapper.insert(entity);
    }
}
