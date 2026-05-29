package com.legal.government.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.legal.government.entity.TodoItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.util.List;

/**
 * TodoItem Mapper接口
 */
@Mapper
public interface TodoItemMapper extends BaseMapper<TodoItem> {

    /**
     * 统计用户今天的待办事项数量
     */
    Long countTodayTodos(@Param("userId") Long userId, @Param("today") LocalDate today);

    /**
     * 查找逾期的待办事项
     */
    List<TodoItem> selectOverdueTodos(@Param("today") LocalDate today);
}
