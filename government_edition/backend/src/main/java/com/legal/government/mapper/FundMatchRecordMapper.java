package com.legal.government.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.legal.government.entity.FundMatchRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;

/**
 * 款项匹配记录Mapper
 */
@Mapper
public interface FundMatchRecordMapper extends BaseMapper<FundMatchRecord> {
    
    /**
     * 根据款项ID查询匹配记录
     */
    @Select("SELECT * FROM fund_match_record " +
            "WHERE fund_transaction_id = #{transactionId} AND deleted = 0 " +
            "ORDER BY match_confidence DESC")
    List<FundMatchRecord> selectByTransactionId(@Param("transactionId") Long transactionId);
    
    /**
     * 根据案件ID查询匹配记录
     */
    @Select("SELECT * FROM fund_match_record " +
            "WHERE case_id = #{caseId} AND deleted = 0 " +
            "ORDER BY create_time DESC")
    List<FundMatchRecord> selectByCaseId(@Param("caseId") Long caseId);
    
    /**
     * 查询匹配置信度最高的记录
     */
    @Select("SELECT * FROM fund_match_record " +
            "WHERE fund_transaction_id = #{transactionId} AND is_final = 1 " +
            "AND status = 'CONFIRMED' AND deleted = 0 " +
            "ORDER BY match_confidence DESC LIMIT 1")
    FundMatchRecord selectBestMatch(@Param("transactionId") Long transactionId);
    
    /**
     * 按匹配类型统计
     */
    @Select("SELECT match_type, COUNT(*) as count, AVG(match_confidence) as avg_confidence " +
            "FROM fund_match_record WHERE deleted = 0 GROUP BY match_type")
    List<FundMatchRecord> countByMatchType();
    
    /**
     * 查询待确认记录
     */
    @Select("SELECT r.*, f.transaction_no, f.amount, f.purpose " +
            "FROM fund_match_record r " +
            "LEFT JOIN fund_transaction f ON r.fund_transaction_id = f.id " +
            "WHERE r.status = 'PENDING' AND r.deleted = 0 " +
            "ORDER BY r.create_time DESC")
    List<FundMatchRecord> selectPendingRecords();
    
    /**
     * 查询用户相关的待确认记录
     */
    @Select("SELECT r.*, f.transaction_no, f.amount, f.purpose " +
            "FROM fund_match_record r " +
            "LEFT JOIN fund_transaction f ON r.fund_transaction_id = f.id " +
            "WHERE r.case_id IN (SELECT case_id FROM supervision_case WHERE handler_id = #{userId}) " +
            "AND r.status = 'PENDING' AND r.deleted = 0 " +
            "ORDER BY r.create_time DESC")
    List<FundMatchRecord> selectPendingByUserId(@Param("userId") Long userId);
}
