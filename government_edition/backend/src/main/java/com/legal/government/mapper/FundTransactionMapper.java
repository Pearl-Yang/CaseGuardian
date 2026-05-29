package com.legal.government.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.legal.government.entity.FundTransaction;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 涉案款项Mapper
 */
@Mapper
public interface FundTransactionMapper extends BaseMapper<FundTransaction> {
    
    /**
     * 根据匹配状态查询
     */
    @Select("SELECT * FROM fund_transaction WHERE match_status = #{matchStatus} AND deleted = 0 ORDER BY arrival_date DESC")
    List<FundTransaction> selectByMatchStatus(@Param("matchStatus") String matchStatus);
    
    /**
     * 根据案件ID查询关联款项
     */
    @Select("SELECT * FROM fund_transaction WHERE match_case_id = #{caseId} AND deleted = 0 ORDER BY arrival_date DESC")
    List<FundTransaction> selectByCaseId(@Param("caseId") Long caseId);
    
    /**
     * 查询未匹配款项
     */
    @Select("SELECT * FROM fund_transaction WHERE match_status = 'UNMATCHED' AND deleted = 0 ORDER BY arrival_date DESC")
    List<FundTransaction> selectUnmatched();
    
    /**
     * 查询待确认款项
     */
    @Select("SELECT * FROM fund_transaction WHERE match_status = 'PENDING_CONFIRM' AND deleted = 0 ORDER BY arrival_date DESC")
    List<FundTransaction> selectPendingConfirm();
    
    /**
     * 根据银行账号查询
     */
    @Select("SELECT * FROM fund_transaction WHERE account_no = #{accountNo} AND deleted = 0 ORDER BY arrival_date DESC")
    List<FundTransaction> selectByAccountNo(@Param("accountNo") String accountNo);
    
    /**
     * 根据金额范围查询
     */
    @Select("SELECT * FROM fund_transaction " +
            "WHERE amount >= #{minAmount} AND amount <= #{maxAmount} " +
            "AND deleted = 0 ORDER BY arrival_date DESC")
    List<FundTransaction> selectByAmountRange(
            @Param("minAmount") BigDecimal minAmount,
            @Param("maxAmount") BigDecimal maxAmount);
    
    /**
     * 根据时间范围查询
     */
    @Select("SELECT * FROM fund_transaction " +
            "WHERE arrival_date BETWEEN #{startTime} AND #{endTime} " +
            "AND deleted = 0 ORDER BY arrival_date DESC")
    List<FundTransaction> selectByTimeRange(
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);
    
    /**
     * 统计各匹配状态数量
     */
    @Select("SELECT match_status, COUNT(*) as count, SUM(amount) as total_amount " +
            "FROM fund_transaction WHERE deleted = 0 GROUP BY match_status")
    List<Map<String, Object>> countByMatchStatus();
    
    /**
     * 查询最近到账款项
     */
    @Select("SELECT * FROM fund_transaction " +
            "WHERE deleted = 0 ORDER BY arrival_date DESC LIMIT #{limit}")
    List<FundTransaction> selectRecent(@Param("limit") int limit);
    
    /**
     * 查询今日到账款项
     */
    @Select("SELECT * FROM fund_transaction " +
            "WHERE DATE(arrival_date) = CURDATE() AND deleted = 0 ORDER BY arrival_date DESC")
    List<FundTransaction> selectTodayArrivals();
}
