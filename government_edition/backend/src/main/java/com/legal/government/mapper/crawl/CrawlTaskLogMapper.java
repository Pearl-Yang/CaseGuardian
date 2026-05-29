package com.legal.government.mapper.crawl;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.legal.government.entity.crawl.CrawlTaskLog;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDateTime;

/**
 * 爬取任务日志Mapper接口
 */
@Mapper
public interface CrawlTaskLogMapper extends BaseMapper<CrawlTaskLog> {

    /**
     * 查询最近的任务日志
     */
    default java.util.List<CrawlTaskLog> findRecentLogs(Integer limit) {
        return this.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<CrawlTaskLog>()
                        .orderByDesc(CrawlTaskLog::getCreateTime)
                        .last("LIMIT " + limit)
        );
    }

    /**
     * 根据任务状态查询
     */
    default java.util.List<CrawlTaskLog> findByStatus(String status) {
        return this.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<CrawlTaskLog>()
                        .eq(CrawlTaskLog::getStatus, status)
                        .orderByDesc(CrawlTaskLog::getCreateTime)
        );
    }

    /**
     * 根据任务类型查询
     */
    default java.util.List<CrawlTaskLog> findByTaskType(String taskType) {
        return this.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<CrawlTaskLog>()
                        .eq(CrawlTaskLog::getTaskType, taskType)
                        .orderByDesc(CrawlTaskLog::getCreateTime)
        );
    }

    /**
     * 根据时间范围查询
     */
    default java.util.List<CrawlTaskLog> findByTimeRange(LocalDateTime start, LocalDateTime end) {
        return this.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<CrawlTaskLog>()
                        .between(CrawlTaskLog::getCreateTime, start, end)
                        .orderByDesc(CrawlTaskLog::getCreateTime)
        );
    }
}
