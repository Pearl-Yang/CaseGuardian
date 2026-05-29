package com.legal.government.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.legal.government.entity.AssetDeadlineWarning;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 涉案财物期限预警Mapper
 */
@Mapper
public interface AssetDeadlineWarningMapper extends BaseMapper<AssetDeadlineWarning> {
    
    /**
     * 根据案件ID查询预警列表
     */
    @Select("SELECT * FROM asset_deadline_warning WHERE case_id = #{caseId} AND deleted = 0 ORDER BY warning_time DESC")
    List<AssetDeadlineWarning> selectByCaseId(@Param("caseId") Long caseId);
    
    /**
     * 根据财物ID查询预警列表
     */
    @Select("SELECT * FROM asset_deadline_warning WHERE asset_id = #{assetId} AND deleted = 0 ORDER BY warning_time DESC")
    List<AssetDeadlineWarning> selectByAssetId(@Param("assetId") Long assetId);
    
    /**
     * 查询即将到期的财物预警
     */
    @Select("SELECT * FROM asset_deadline_warning " +
            "WHERE stage_deadline_date <= DATE_ADD(CURDATE(), INTERVAL #{days} DAY) " +
            "AND stage_deadline_date >= CURDATE() " +
            "AND handle_status IN ('PENDING', 'PROCESSING') " +
            "AND deleted = 0 " +
            "ORDER BY remaining_days ASC")
    List<AssetDeadlineWarning> selectExpiringWarnings(@Param("days") Integer days);
    
    /**
     * 查询已超期的财物预警
     */
    @Select("SELECT * FROM asset_deadline_warning " +
            "WHERE stage_deadline_date < CURDATE() " +
            "AND warning_status != 'OVERDUE' " +
            "AND deleted = 0 " +
            "ORDER BY stage_deadline_date ASC")
    List<AssetDeadlineWarning> selectOverdueWarnings();
    
    /**
     * 根据预警级别查询
     */
    @Select("SELECT * FROM asset_deadline_warning " +
            "WHERE warning_level = #{level} " +
            "AND handle_status = 'PENDING' " +
            "AND deleted = 0 " +
            "ORDER BY remaining_days ASC")
    List<AssetDeadlineWarning> selectByWarningLevel(@Param("level") String level);
    
    /**
     * 根据处理状态查询
     */
    @Select("SELECT * FROM asset_deadline_warning " +
            "WHERE handle_status = #{status} " +
            "AND deleted = 0 " +
            "ORDER BY warning_time DESC")
    List<AssetDeadlineWarning> selectByHandleStatus(@Param("status") String status);
    
    /**
     * 统计各风险等级数量
     */
    @Select("SELECT warning_level, COUNT(*) as count " +
            "FROM asset_deadline_warning " +
            "WHERE handle_status = 'PENDING' AND deleted = 0 " +
            "GROUP BY warning_level")
    List<Map<String, Object>> countByWarningLevel();
    
    /**
     * 统计各流程阶段数量
     */
    @Select("SELECT current_stage, COUNT(*) as count " +
            "FROM asset_deadline_warning " +
            "WHERE deleted = 0 " +
            "GROUP BY current_stage")
    List<Map<String, Object>> countByCurrentStage();
    
    /**
     * 统计待处理预警总数
     */
    @Select("SELECT COUNT(*) FROM asset_deadline_warning " +
            "WHERE handle_status = 'PENDING' AND deleted = 0")
    int countPendingWarnings();
    
    /**
     * 根据创建人查询预警
     */
    @Select("SELECT * FROM asset_deadline_warning " +
            "WHERE create_user_id = #{userId} " +
            "AND deleted = 0 " +
            "ORDER BY warning_time DESC")
    List<AssetDeadlineWarning> selectByCreateUserId(@Param("userId") Long userId);
    
    /**
     * 查询某案件下特定阶段的预警
     */
    @Select("SELECT * FROM asset_deadline_warning " +
            "WHERE case_id = #{caseId} " +
            "AND current_stage = #{stage} " +
            "AND deleted = 0")
    List<AssetDeadlineWarning> selectByCaseIdAndStage(
            @Param("caseId") Long caseId, 
            @Param("stage") String stage);
    
    /**
     * 更新预警状态
     */
    @Select("UPDATE asset_deadline_warning " +
            "SET warning_status = #{status} " +
            "WHERE id = #{id}")
    void updateWarningStatus(@Param("id") Long id, @Param("status") String status);
    
    /**
     * 查询今日需提醒的预警
     */
    @Select("SELECT * FROM asset_deadline_warning " +
            "WHERE DATE(first_remind_time) = CURDATE() " +
            "OR DATE(second_remind_time) = CURDATE() " +
            "AND handle_status = 'PENDING' " +
            "AND deleted = 0")
    List<AssetDeadlineWarning> selectTodayReminders();
}
