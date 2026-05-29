package com.legal.government.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 学习统计Mapper接口
 */
@Mapper
public interface LearningStatisticsMapper {

    /**
     * 获取每日统计
     */
    @Select("SELECT stat_date as statDate, study_duration as studyDuration, practice_count as practiceCount, " +
            "correct_rate as correctRate, knowledge_coverage as knowledgeCoverage " +
            "FROM learning_statistics WHERE stat_date BETWEEN #{startDate} AND #{endDate} ORDER BY stat_date")
    List<Map<String, Object>> getDailyStats(@Param("startDate") String startDate, @Param("endDate") String endDate);

    /**
     * 获取用户学习统计
     */
    @Select("SELECT user_id as userId, COUNT(*) as totalDays, SUM(study_duration) as totalDuration, " +
            "AVG(correct_rate) as avgCorrectRate FROM learning_statistics WHERE user_id = #{userId}")
    Map<String, Object> getUserStatistics(@Param("userId") Long userId);

    /**
     * 获取排名列表
     */
    @Select("SELECT u.id, u.real_name as name, d.department as departmentName, " +
            "SUM(ls.study_duration) as totalStudyTime, " +
            "AVG(ls.correct_rate) as avgCorrectRate, " +
            "COUNT(DISTINCT ls.stat_date) as activeDays " +
            "FROM sys_user u " +
            "LEFT JOIN learning_statistics ls ON u.id = ls.user_id " +
            "LEFT JOIN sys_dept d ON u.department_id = d.id " +
            "WHERE #{level} = 'all' OR u.department_id = #{deptId} " +
            "GROUP BY u.id, u.real_name, d.department " +
            "ORDER BY totalStudyTime DESC LIMIT #{limit}")
    List<Map<String, Object>> getRankingList(@Param("level") String level, @Param("deptId") Long deptId, @Param("limit") int limit);

    /**
     * 获取知识覆盖面
     */
    @Select("SELECT category, COUNT(*) as count FROM legal_knowledge GROUP BY category")
    Map<String, Object> getKnowledgeCoverage();

    /**
     * 获取学习趋势
     */
    @Select("SELECT DATE(stat_date) as date, SUM(study_duration) as totalDuration, " +
            "AVG(correct_rate) as avgCorrectRate " +
            "FROM learning_statistics " +
            "WHERE stat_date >= DATE_SUB(CURDATE(), INTERVAL #{days} DAY) " +
            "GROUP BY DATE(stat_date) ORDER BY date")
    Map<String, Object> getLearningTrend(@Param("days") int days);
}
