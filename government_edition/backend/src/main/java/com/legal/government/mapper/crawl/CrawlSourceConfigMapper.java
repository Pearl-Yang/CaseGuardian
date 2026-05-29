package com.legal.government.mapper.crawl;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.legal.government.entity.crawl.CrawlSourceConfig;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDateTime;

/**
 * 爬虫数据源配置Mapper接口
 */
@Mapper
public interface CrawlSourceConfigMapper extends BaseMapper<CrawlSourceConfig> {

    /**
     * 根据数据源名称查询
     */
    default CrawlSourceConfig findBySourceName(String sourceName) {
        return this.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<CrawlSourceConfig>()
                        .eq(CrawlSourceConfig::getSourceName, sourceName)
        );
    }

    /**
     * 查询所有启用的数据源
     */
    default java.util.List<CrawlSourceConfig> findAllActive() {
        return this.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<CrawlSourceConfig>()
                        .eq(CrawlSourceConfig::getIsActive, 1)
                        .orderByAsc(CrawlSourceConfig::getId)
        );
    }

    /**
     * 查询需要执行的数据源（下次爬取时间<=当前时间）
     */
    default java.util.List<CrawlSourceConfig> findNeedCrawl(LocalDateTime now) {
        return this.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<CrawlSourceConfig>()
                        .eq(CrawlSourceConfig::getIsActive, 1)
                        .le(CrawlSourceConfig::getNextCrawlTime, now)
                        .orderByAsc(CrawlSourceConfig::getNextCrawlTime)
        );
    }

    /**
     * 根据类型查询
     */
    default java.util.List<CrawlSourceConfig> findBySourceType(String sourceType) {
        return this.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<CrawlSourceConfig>()
                        .eq(CrawlSourceConfig::getSourceType, sourceType)
                        .eq(CrawlSourceConfig::getIsActive, 1)
        );
    }
}
