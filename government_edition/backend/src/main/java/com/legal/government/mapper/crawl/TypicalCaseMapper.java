package com.legal.government.mapper.crawl;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.legal.government.entity.crawl.TypicalCase;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;

/**
 * 典型案例Mapper接口
 */
@Mapper
public interface TypicalCaseMapper extends BaseMapper<TypicalCase> {

    /**
     * 根据案件编号查询是否已存在
     */
    default Long countByCaseNo(@Param("caseNo") String caseNo) {
        return this.selectCount(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<TypicalCase>()
                        .eq(TypicalCase::getCaseNo, caseNo)
                        .eq(TypicalCase::getDeleted, 0)
        );
    }

    /**
     * 根据案件标题和类型查询
     */
    default Long countByTitleAndType(@Param("title") String title, @Param("type") String caseType) {
        return this.selectCount(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<TypicalCase>()
                        .eq(TypicalCase::getCaseTitle, title)
                        .eq(TypicalCase::getCaseType, caseType)
                        .eq(TypicalCase::getDeleted, 0)
        );
    }

    /**
     * 根据爬取时间范围查询
     */
    default java.util.List<TypicalCase> findByCrawlTimeBetween(LocalDateTime start, LocalDateTime end) {
        return this.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<TypicalCase>()
                        .between(TypicalCase::getCrawlTime, start, end)
                        .eq(TypicalCase::getDeleted, 0)
                        .orderByDesc(TypicalCase::getCrawlTime)
        );
    }

    /**
     * 根据案件类型和发布时间查询
     */
    default java.util.List<TypicalCase> findByTypeAndPublishDate(String caseType, java.util.Date startDate, java.util.Date endDate) {
        return this.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<TypicalCase>()
                        .eq(TypicalCase::getCaseType, caseType)
                        .between(TypicalCase::getPublishDate, startDate, endDate)
                        .eq(TypicalCase::getDeleted, 0)
                        .orderByDesc(TypicalCase::getPublishDate)
        );
    }

    /**
     * 全文搜索（通过标题、案由、事实、结果）
     */
    default java.util.List<TypicalCase> fullTextSearch(String keyword) {
        return this.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<TypicalCase>()
                        .like(TypicalCase::getCaseTitle, keyword)
                        .or()
                        .like(TypicalCase::getCaseCause, keyword)
                        .or()
                        .like(TypicalCase::getFacts, keyword)
                        .or()
                        .like(TypicalCase::getJudgmentResult, keyword)
                        .eq(TypicalCase::getDeleted, 0)
                        .last("LIMIT 100")
        );
    }
}
