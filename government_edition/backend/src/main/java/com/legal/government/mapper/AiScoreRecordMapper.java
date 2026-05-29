package com.legal.government.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.legal.government.entity.AiScoreRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * AI评分记录Mapper接口
 */
@Mapper
public interface AiScoreRecordMapper extends BaseMapper<AiScoreRecord> {

    /**
     * 分页查询评分记录
     */
    @Select("SELECT * FROM ai_score_record WHERE deleted = 0 ORDER BY create_time DESC")
    IPage<AiScoreRecord> selectPageList(Page<AiScoreRecord> page);

    /**
     * 根据案件ID查询评分记录
     */
    @Select("SELECT * FROM ai_score_record WHERE case_id = #{caseId} AND deleted = 0 ORDER BY assessment_time DESC")
    List<AiScoreRecord> selectByCaseId(@Param("caseId") Long caseId);

    /**
     * 根据承办人ID查询评分记录
     */
    @Select("SELECT * FROM ai_score_record WHERE handler_id = #{handlerId} AND deleted = 0 ORDER BY assessment_time DESC")
    List<AiScoreRecord> selectByHandlerId(@Param("handlerId") Long handlerId);

    /**
     * 根据部门ID查询评分记录
     */
    @Select("SELECT * FROM ai_score_record WHERE department_id = #{departmentId} AND deleted = 0 ORDER BY assessment_time DESC")
    IPage<AiScoreRecord> selectByDepartmentId(Page<AiScoreRecord> page, @Param("departmentId") Long departmentId);

    /**
     * 查询最近N条评分记录
     */
    @Select("SELECT * FROM ai_score_record WHERE deleted = 0 ORDER BY assessment_time DESC LIMIT #{limit}")
    List<AiScoreRecord> selectRecentRecords(@Param("limit") Integer limit);

    /**
     * 按时间范围查询
     */
    @Select("SELECT * FROM ai_score_record WHERE deleted = 0 AND assessment_time BETWEEN #{startTime} AND #{endTime} ORDER BY assessment_time DESC")
    List<AiScoreRecord> selectByTimeRange(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);

    /**
     * 根据评分等级查询
     */
    @Select("SELECT * FROM ai_score_record WHERE score_level = #{level} AND deleted = 0 ORDER BY total_score DESC")
    List<AiScoreRecord> selectByLevel(@Param("level") String level);

    /**
     * 获取评分统计（部门维度）
     */
    @Select("SELECT department_name as departmentName, " +
            "COUNT(*) as totalCount, " +
            "AVG(total_score) as avgScore, " +
            "SUM(CASE WHEN score_level = 'EXCELLENT' THEN 1 ELSE 0 END) as excellentCount, " +
            "SUM(CASE WHEN score_level = 'GOOD' THEN 1 ELSE 0 END) as goodCount, " +
            "SUM(CASE WHEN score_level = 'QUALIFIED' THEN 1 ELSE 0 END) as qualifiedCount, " +
            "SUM(CASE WHEN score_level = 'UNQUALIFIED' THEN 1 ELSE 0 END) as unqualifiedCount " +
            "FROM ai_score_record WHERE deleted = 0 GROUP BY department_name")
    List<Map<String, Object>> selectDepartmentStatistics();

    /**
     * 获取评分统计（承办人维度）
     */
    @Select("SELECT handler_name as handlerName, department_name as departmentName, " +
            "COUNT(*) as totalCount, " +
            "AVG(total_score) as avgScore, " +
            "MAX(total_score) as maxScore, " +
            "MIN(total_score) as minScore " +
            "FROM ai_score_record WHERE deleted = 0 GROUP BY handler_name, department_name")
    List<Map<String, Object>> selectHandlerStatistics();

    /**
     * 获取评分趋势（按月统计）
     */
    @Select("SELECT DATE_FORMAT(assessment_time, '%Y-%m') as month, " +
            "COUNT(*) as totalCount, " +
            "AVG(total_score) as avgScore " +
            "FROM ai_score_record WHERE deleted = 0 AND assessment_time IS NOT NULL " +
            "GROUP BY DATE_FORMAT(assessment_time, '%Y-%m') " +
            "ORDER BY month DESC LIMIT 12")
    List<Map<String, Object>> selectMonthlyTrend();

    /**
     * 批量更新审核状态
     */
    @Update("<script>" +
            "UPDATE ai_score_record SET review_status = #{reviewStatus}, review_time = NOW() " +
            "WHERE id IN " +
            "<foreach collection='ids' item='id' open='(' separator=',' close=')'>" +
            "#{id}" +
            "</foreach>" +
            "</script>")
    int batchUpdateReviewStatus(@Param("ids") List<Long> ids, @Param("reviewStatus") String reviewStatus);

    /**
     * 条件查询（动态SQL）
     */
    @Select("<script>" +
            "SELECT * FROM ai_score_record WHERE deleted = 0 " +
            "<if test='caseNo != null'> AND case_no LIKE CONCAT('%', #{caseNo}, '%') </if>" +
            "<if test='handlerName != null'> AND handler_name LIKE CONCAT('%', #{handlerName}, '%') </if>" +
            "<if test='departmentId != null'> AND department_id = #{departmentId} </if>" +
            "<if test='scoreLevel != null'> AND score_level = #{scoreLevel} </if>" +
            "<if test='startTime != null'> AND assessment_time &gt;= #{startTime} </if>" +
            "<if test='endTime != null'> AND assessment_time &lt;= #{endTime} </if>" +
            "ORDER BY assessment_time DESC" +
            "</script>")
    IPage<AiScoreRecord> selectByConditions(Page<AiScoreRecord> page,
                                           @Param("caseNo") String caseNo,
                                           @Param("handlerName") String handlerName,
                                           @Param("departmentId") Long departmentId,
                                           @Param("scoreLevel") String scoreLevel,
                                           @Param("startTime") LocalDateTime startTime,
                                           @Param("endTime") LocalDateTime endTime);
}
