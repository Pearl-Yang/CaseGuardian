package com.legal.government.mapper.crawl;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.legal.government.entity.crawl.LegalRegulation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;

/**
 * 法律法规Mapper接口
 */
@Mapper
public interface LegalRegulationMapper extends BaseMapper<LegalRegulation> {

    /**
     * 根据标题和类型查询是否已存在
     */
    default Long countByTitleAndType(@Param("title") String title, @Param("type") String type) {
        return this.selectCount(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<LegalRegulation>()
                        .eq(LegalRegulation::getTitle, title)
                        .eq(LegalRegulation::getRegulationType, type)
                        .eq(LegalRegulation::getDeleted, 0)
        );
    }

    /**
     * 批量插入（避免重复）
     */
    default int upsertBatch(java.util.List<LegalRegulation> list) {
        if (list == null || list.isEmpty()) {
            return 0;
        }
        int count = 0;
        for (LegalRegulation regulation : list) {
            Long exists = countByTitleAndType(regulation.getTitle(), regulation.getRegulationType());
            if (exists == null || exists == 0) {
                this.insert(regulation);
                count++;
            }
        }
        return count;
    }

    /**
     * 根据爬取时间范围查询
     */
    default java.util.List<LegalRegulation> findByCrawlTimeBetween(LocalDateTime start, LocalDateTime end) {
        return this.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<LegalRegulation>()
                        .between(LegalRegulation::getCrawlTime, start, end)
                        .eq(LegalRegulation::getDeleted, 0)
                        .orderByDesc(LegalRegulation::getCrawlTime)
        );
    }
}
