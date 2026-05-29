package com.legal.government.mapper.crawl;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.legal.government.entity.crawl.CaseDocumentSpec;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 案件文档规范Mapper接口
 */
@Mapper
public interface CaseDocumentSpecMapper extends BaseMapper<CaseDocumentSpec> {

    /**
     * 根据文书编码查询
     */
    default CaseDocumentSpec findByDocumentCode(String documentCode) {
        return this.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<CaseDocumentSpec>()
                        .eq(CaseDocumentSpec::getDocumentCode, documentCode)
                        .eq(CaseDocumentSpec::getDeleted, 0)
        );
    }

    /**
     * 根据类别查询
     */
    default List<CaseDocumentSpec> findByCategory(String category) {
        return this.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<CaseDocumentSpec>()
                        .eq(CaseDocumentSpec::getCategory, category)
                        .eq(CaseDocumentSpec::getDeleted, 0)
                        .orderByAsc(CaseDocumentSpec::getOrderIndex)
        );
    }

    /**
     * 根据适用阶段查询
     */
    default List<CaseDocumentSpec> findByApplicableStage(String stage) {
        return this.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<CaseDocumentSpec>()
                        .like(CaseDocumentSpec::getApplicableStage, stage)
                        .eq(CaseDocumentSpec::getDeleted, 0)
                        .orderByAsc(CaseDocumentSpec::getOrderIndex)
        );
    }

    /**
     * 获取所有文档类别
     */
    default List<String> listAllCategories() {
        return this.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<CaseDocumentSpec>()
                        .select(CaseDocumentSpec::getCategory)
                        .eq(CaseDocumentSpec::getDeleted, 0)
                        .isNotNull(CaseDocumentSpec::getCategory)
                        .orderByAsc(CaseDocumentSpec::getCategory)
        ).stream().map(CaseDocumentSpec::getCategory).filter(c -> c != null).distinct().collect(java.util.stream.Collectors.toList());
    }
}
