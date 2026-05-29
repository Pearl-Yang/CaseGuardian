package com.legal.government.mapper.crawl;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.legal.government.entity.crawl.ProcuratorialWorkSpec;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 检察院工作规范Mapper接口
 */
@Mapper
public interface ProcuratorialWorkSpecMapper extends BaseMapper<ProcuratorialWorkSpec> {

    /**
     * 根据规范编码查询
     */
    default ProcuratorialWorkSpec findBySpecCode(String specCode) {
        return this.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<ProcuratorialWorkSpec>()
                        .eq(ProcuratorialWorkSpec::getSpecCode, specCode)
                        .eq(ProcuratorialWorkSpec::getDeleted, 0)
        );
    }

    /**
     * 根据规范类型查询
     */
    default List<ProcuratorialWorkSpec> findBySpecType(String specType) {
        return this.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<ProcuratorialWorkSpec>()
                        .eq(ProcuratorialWorkSpec::getSpecType, specType)
                        .eq(ProcuratorialWorkSpec::getDeleted, 0)
                        .orderByAsc(ProcuratorialWorkSpec::getId)
        );
    }

    /**
     * 根据业务类别查询
     */
    default List<ProcuratorialWorkSpec> findByCategory(String category) {
        return this.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<ProcuratorialWorkSpec>()
                        .eq(ProcuratorialWorkSpec::getCategory, category)
                        .eq(ProcuratorialWorkSpec::getDeleted, 0)
        );
    }

    /**
     * 根据适用部门查询
     */
    default List<ProcuratorialWorkSpec> findByDepartment(String department) {
        return this.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<ProcuratorialWorkSpec>()
                        .eq(ProcuratorialWorkSpec::getDepartment, department)
                        .eq(ProcuratorialWorkSpec::getDeleted, 0)
        );
    }
}
