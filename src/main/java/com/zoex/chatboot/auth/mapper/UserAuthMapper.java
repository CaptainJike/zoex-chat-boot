package com.zoex.chatboot.auth.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zoex.chatboot.auth.entity.UserAuthEntity;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserAuthMapper extends BaseMapper<UserAuthEntity> {
}
