package com.legal.government.mapper.crawl;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.legal.government.entity.crawl.CaseProcedureSpec;
import org.apache.ibatis.annotations.Mapper;

/**
 * 案件流程规范Mapper接口
 */
@Mapper
public interface CaseProcedureSpecMapper extends BaseMapper<CaseProcedureSpec> {

    /**
     * 根据流程编码查询
     */
    default CaseProcedureSpec findByProcedureCode(String procedureCode) {
        return this.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<CaseProcedureSpec>()
                        .eq(CaseProcedureSpec::getProcedureCode, procedureCode)
                        .eq(CaseProcedureSpec::getDeleted, 0)
        );
    }

    /**
     * 根据类别和阶段查询
     */
    default java.util.List<CaseProcedureSpec> findByCategoryAndStage(String category, String stage) {
        return this.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<CaseProcedureSpec>()
                        .eq(CaseProcedureSpec::getCategory, category)
                        .eq(CaseProcedureSpec::getStage, stage)
                        .eq(CaseProcedureSpec::getDeleted, 0)
                        .orderByAsc(CaseProcedureSpec::getOrderIndex)
        );
    }

    /**
     * 根据类别查询所有流程节点
     */
    default java.util.List<CaseProcedureSpec> findByCategory(String category) {
        return this.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<CaseProcedureSpec>()
                        .eq(CaseProcedureSpec::getCategory, category)
                        .eq(CaseProcedureSpec::getDeleted, 0)
                        .orderByAsc(CaseProcedureSpec::getStage)
                        .orderByAsc(CaseProcedureSpec::getOrderIndex)
        );
    }

    /**
     * 获取所有阶段列表
     */
    default java.util.List<String> listAllStages() {
        return this.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<CaseProcedureSpec>()
                        .select(CaseProcedureSpec::getStage)
                        .eq(CaseProcedureSpec::getDeleted, 0)
                        .isNotNull(CaseProcedureSpec::getStage)
                        .orderByAsc(CaseProcedureSpec::getStage)
        ).stream().map(CaseProcedureSpec::getStage).filter(s -> s != null).distinct().collect(java.util.stream.Collectors.toList());
    }
}
