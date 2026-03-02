package com.zoex.chatboot.chat.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zoex.chatboot.chat.entity.ChatMessageEntity;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ChatMessageMapper extends BaseMapper<ChatMessageEntity> {
}
