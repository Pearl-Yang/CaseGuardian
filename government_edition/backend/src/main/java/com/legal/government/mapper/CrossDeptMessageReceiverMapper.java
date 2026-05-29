package com.legal.government.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.legal.government.entity.CrossDeptMessageReceiver;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;

/**
 * 跨部门消息接收记录Mapper
 */
@Mapper
public interface CrossDeptMessageReceiverMapper extends BaseMapper<CrossDeptMessageReceiver> {
    
    /**
     * 根据消息ID查询所有接收人
     */
    @Select("SELECT * FROM cross_dept_message_receiver WHERE message_id = #{messageId} AND deleted = 0")
    List<CrossDeptMessageReceiver> selectByMessageId(@Param("messageId") Long messageId);
    
    /**
     * 根据接收人ID查询未读消息
     */
    @Select("SELECT r.*, m.message_title, m.message_type, m.source_org_type, m.source_org_name, m.priority " +
            "FROM cross_dept_message_receiver r " +
            "LEFT JOIN cross_dept_message m ON r.message_id = m.id " +
            "WHERE r.receiver_user_id = #{userId} AND r.status = 'UNREAD' " +
            "AND r.deleted = 0 AND m.deleted = 0 " +
            "ORDER BY r.create_time DESC")
    List<CrossDeptMessageReceiver> selectUnreadByUserId(@Param("userId") Long userId);
    
    /**
     * 统计用户未读消息数
     */
    @Select("SELECT COUNT(*) FROM cross_dept_message_receiver " +
            "WHERE receiver_user_id = #{userId} AND status = 'UNREAD' AND deleted = 0")
    int countUnreadByUserId(@Param("userId") Long userId);
    
    /**
     * 批量更新已读状态
     */
    @Select("UPDATE cross_dept_message_receiver SET status = 'READ', read_time = NOW() " +
            "WHERE message_id = #{messageId} AND receiver_user_id = #{userId} AND deleted = 0")
    void markAsRead(@Param("messageId") Long messageId, @Param("userId") Long userId);
    
    /**
     * 标记消息为已确认
     */
    @Select("UPDATE cross_dept_message_receiver SET status = 'CONFIRMED', confirm_time = NOW() " +
            "WHERE message_id = #{messageId} AND receiver_user_id = #{userId} AND deleted = 0")
    void markAsConfirmed(@Param("messageId") Long messageId, @Param("userId") Long userId);
}
