package com.legal.government.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.legal.government.entity.CaseAsset;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.math.BigDecimal;

/**
 * 案件财物信息Mapper接口
 */
@Mapper
public interface CaseAssetMapper extends BaseMapper<CaseAsset> {

    /**
     * 根据案件ID查询财物列表
     */
    List<CaseAsset> selectByCaseId(@Param("caseId") Long caseId);

    /**
     * 根据财物类型统计数量
     */
    List<Map<String, Object>> countByAssetType(@Param("caseId") Long caseId);

    /**
     * 根据财物状态统计数量
     */
    List<Map<String, Object>> countByStatus(@Param("caseId") Long caseId);

    /**
     * 统计财物总价值
     */
    BigDecimal sumTotalValue(@Param("caseId") Long caseId);

    /**
     * 根据保管人查询财物
     */
    List<CaseAsset> selectByCustodian(@Param("custodian") String custodian);

    /**
     * 查询即将到期财物（保管超期）
     */
    List<CaseAsset> selectExpiringAssets(@Param("daysBefore") Integer daysBefore);
}
