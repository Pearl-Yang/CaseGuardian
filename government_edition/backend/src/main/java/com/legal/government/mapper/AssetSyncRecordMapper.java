package com.legal.government.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.legal.government.entity.AssetSyncRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 财物同步记录Mapper接口
 */
@Mapper
public interface AssetSyncRecordMapper extends BaseMapper<AssetSyncRecord> {

    /**
     * 根据案件ID查询同步记录
     */
    List<AssetSyncRecord> selectByCaseId(@Param("caseId") Long caseId);

    /**
     * 根据案件ID查询最新同步记录
     */
    AssetSyncRecord selectLatestByCaseId(@Param("caseId") Long caseId);

    /**
     * 根据案件ID查询最新统计快照
     */
    String selectLatestSnapshotByCaseId(@Param("caseId") Long caseId);

    /**
     * 根据案件ID获取最新版本号
     */
    Integer selectMaxVersionByCaseId(@Param("caseId") Long caseId);

    /**
     * 根据部门ID查询同步记录
     */
    List<AssetSyncRecord> selectByDepartmentId(@Param("departmentId") Long departmentId);

    /**
     * 查询部门统计汇总
     */
    List<Map<String, Object>> selectDeptAssetSummary(@Param("departmentId") Long departmentId);

    /**
     * 查询全院统计汇总
     */
    List<Map<String, Object>> selectCourtAssetSummary();

    /**
     * 查询待同步记录
     */
    List<AssetSyncRecord> selectPendingSync();

    /**
     * 查询指定时间范围内的同步记录
     */
    List<AssetSyncRecord> selectByDateRange(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    /**
     * 按版本号查询同步记录
     */
    List<AssetSyncRecord> selectByVersion(
            @Param("caseId") Long caseId,
            @Param("version") Integer version);

    /**
     * 获取部门财物统计
     */
    Map<String, Object> selectDeptAssetStatistics(@Param("departmentId") Long departmentId);

    /**
     * 获取全院财物统计
     */
    Map<String, Object> selectCourtAssetStatistics();

    /**
     * 查询待评审财物（评审周期内变更的）
     */
    List<AssetSyncRecord> selectForReview(
            @Param("departmentId") Long departmentId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    /**
     * 批量更新同步状态
     */
    int batchUpdateSyncStatus(
            @Param("ids") List<Long> ids,
            @Param("status") String status,
            @Param("syncTime") LocalDateTime syncTime);
}
