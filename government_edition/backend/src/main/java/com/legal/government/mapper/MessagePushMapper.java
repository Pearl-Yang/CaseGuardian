package com.legal.government.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.legal.government.entity.MessagePush;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * MessagePush Mapper接口
 */
@Mapper
public interface MessagePushMapper extends BaseMapper<MessagePush> {

    /**
     * 统计指定用户未读消息数
     */
    Long countUnreadByUserId(@Param("userId") Long userId);

    /**
     * 批量标记已读
     */
    int batchMarkAsRead(@Param("messageIds") List<Long> messageIds, @Param("userId") Long userId);

    /**
     * 统计指定期限的提醒数量
     */
    Long countByDeadlineAndUser(@Param("deadlineId") Long deadlineId, @Param("userId") Long userId);
}
