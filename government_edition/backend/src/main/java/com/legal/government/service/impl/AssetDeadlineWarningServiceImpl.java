package com.legal.government.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.legal.government.entity.AssetDeadlineWarning;
import com.legal.government.entity.CaseAsset;
import com.legal.government.entity.CaseInfo;
import com.legal.government.mapper.AssetDeadlineWarningMapper;
import com.legal.government.mapper.CaseAssetMapper;
import com.legal.government.mapper.CaseInfoMapper;
import com.legal.government.service.AssetDeadlineWarningService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;

/**
 * 涉案财物期限预警服务实现类
 */
@Service
public class AssetDeadlineWarningServiceImpl extends ServiceImpl<AssetDeadlineWarningMapper, AssetDeadlineWarning> 
        implements AssetDeadlineWarningService {
    
    @Autowired
    private AssetDeadlineWarningMapper warningMapper;
    
    @Autowired
    private CaseAssetMapper assetMapper;
    
    @Autowired
    private CaseInfoMapper caseInfoMapper;
    
    /** 各流程阶段的法定时限天数配置 */
    private static final Map<String, Integer> LEGAL_DEADLINE_DAYS = new HashMap<>();
    /** 各流程阶段的下一步操作建议 */
    private static final Map<String, Map<String, String>> NEXT_OPERATION_SUGGESTIONS = new HashMap<>();
    
    static {
        // 查封阶段 - 法定时限
        LEGAL_DEADLINE_DAYS.put(AssetDeadlineWarning.STAGE_SEIZURE, 30);
        // 扣押阶段 - 法定时限
        LEGAL_DEADLINE_DAYS.put(AssetDeadlineWarning.STAGE_DETAIN, 30);
        // 冻结阶段 - 法定时限（冻结期限最长1年）
        LEGAL_DEADLINE_DAYS.put(AssetDeadlineWarning.STAGE_FREEZE, 365);
        // 没收阶段 - 法定时限
        LEGAL_DEADLINE_DAYS.put(AssetDeadlineWarning.STAGE_FORFEIT, 60);
        // 返还阶段 - 法定时限
        LEGAL_DEADLINE_DAYS.put(AssetDeadlineWarning.STAGE_RETURN, 30);
        // 销毁阶段 - 法定时限
        LEGAL_DEADLINE_DAYS.put(AssetDeadlineWarning.STAGE_DESTROY, 30);
        
        // 下一步操作建议配置
        initNextOperationSuggestions();
    }
    
    private static void initNextOperationSuggestions() {
        // 查封 -> 下一步可以是扣押或解封
        Map<String, String> seizureMap = new HashMap<>();
        seizureMap.put("DETAIN", "请及时将查封物品转为扣押状态，完善证据链");
        seizureMap.put("RETURN", "查封期限届满，请及时办理解封手续");
        seizureMap.put("FORFEIT", "案件审结，请依法办理财物没收手续");
        NEXT_OPERATION_SUGGESTIONS.put(AssetDeadlineWarning.STAGE_SEIZURE, seizureMap);
        
        // 扣押 -> 下一步可以是没收或返还
        Map<String, String> detainMap = new HashMap<>();
        detainMap.put("FORFEIT", "请依法办理财物没收手续");
        detainMap.put("RETURN", "案件审结，请及时办理返还手续");
        detainMap.put("DESTROY", "请依法对涉案违禁品进行销毁处理");
        NEXT_OPERATION_SUGGESTIONS.put(AssetDeadlineWarning.STAGE_DETAIN, detainMap);
        
        // 冻结 -> 下一步可以是解冻返还或没收
        Map<String, String> freezeMap = new HashMap<>();
        freezeMap.put("RETURN", "冻结期限届满，请及时办理解冻返还手续");
        freezeMap.put("FORFEIT", "请依法将冻结款项转为没收");
        NEXT_OPERATION_SUGGESTIONS.put(AssetDeadlineWarning.STAGE_FREEZE, freezeMap);
        
        // 没收 -> 下一步可以是上缴国库或销毁
        Map<String, String> forfeitMap = new HashMap<>();
        forfeitMap.put("RETURN", "没收决定被撤销，请及时办理返还");
        forfeitMap.put("DESTROY", "请依法对没收物品进行销毁处理");
        NEXT_OPERATION_SUGGESTIONS.put(AssetDeadlineWarning.STAGE_FORFEIT, forfeitMap);
        
        // 返还 -> 完成流程
        Map<String, String> returnMap = new HashMap<>();
        returnMap.put("COMPLETE", "财物已成功返还当事人");
        NEXT_OPERATION_SUGGESTIONS.put(AssetDeadlineWarning.STAGE_RETURN, returnMap);
        
        // 销毁 -> 完成流程
        Map<String, String> destroyMap = new HashMap<>();
        destroyMap.put("COMPLETE", "涉案物品已依法销毁");
        NEXT_OPERATION_SUGGESTIONS.put(AssetDeadlineWarning.STAGE_DESTROY, destroyMap);
    }
    
    @Override
    public List<AssetDeadlineWarning> getWarningsByCaseId(Long caseId) {
        return warningMapper.selectByCaseId(caseId);
    }
    
    @Override
    public List<AssetDeadlineWarning> getWarningsByAssetId(Long assetId) {
        return warningMapper.selectByAssetId(assetId);
    }
    
    @Override
    public List<AssetDeadlineWarning> getExpiringWarnings(Integer daysBefore) {
        if (daysBefore == null || daysBefore < 1) {
            daysBefore = 7;
        }
        return warningMapper.selectExpiringWarnings(daysBefore);
    }
    
    @Override
    public List<AssetDeadlineWarning> getOverdueWarnings() {
        return warningMapper.selectOverdueWarnings();
    }
    
    @Override
    public List<AssetDeadlineWarning> getWarningsByLevel(String level) {
        return warningMapper.selectByWarningLevel(level);
    }
    
    @Override
    public List<AssetDeadlineWarning> getWarningsByStatus(String status) {
        return warningMapper.selectByHandleStatus(status);
    }
    
    @Override
    public Map<String, Object> getWarningStatistics() {
        Map<String, Object> stats = new HashMap<>();
        
        // 待处理总数
        stats.put("pendingCount", getPendingWarningsCount());
        
        // 各风险等级统计
        stats.put("levelStats", getLevelStatistics());
        
        // 各流程阶段统计
        stats.put("stageStats", getStageStatistics());
        
        // 即将到期统计
        stats.put("expiringCount", warningMapper.selectExpiringWarnings(7).size());
        
        // 已超期统计
        stats.put("overdueCount", warningMapper.selectOverdueWarnings().size());
        
        return stats;
    }
    
    @Override
    public List<Map<String, Object>> getLevelStatistics() {
        return warningMapper.countByWarningLevel();
    }
    
    @Override
    public List<Map<String, Object>> getStageStatistics() {
        return warningMapper.countByCurrentStage();
    }
    
    @Override
    @Transactional
    public boolean createWarning(AssetDeadlineWarning warning) {
        // 计算剩余天数
        warning.calculateRemainingDays();
        
        // 计算预警级别
        warning.setWarningLevel(warning.calculateWarningLevel());
        
        // 设置预警状态
        if (warning.getWarningStatus() == null) {
            warning.setWarningStatus(AssetDeadlineWarning.STATUS_NORMAL);
        }
        
        // 设置处理状态
        if (warning.getHandleStatus() == null) {
            warning.setHandleStatus(AssetDeadlineWarning.HANDLE_PENDING);
        }
        
        // 设置预警时间
        warning.setWarningTime(LocalDateTime.now());
        
        // 设置创建时间
        warning.setCreateTime(LocalDateTime.now());
        
        // 设置默认提前提醒天数
        if (warning.getCustomRemindDays() == null) {
            warning.setCustomRemindDays(3);
        }
        
        // 计算首次和二次提醒时间
        if (warning.getStageDeadlineDate() != null) {
            warning.setFirstRemindTime(warning.getStageDeadlineDate().minusDays(
                    warning.getCustomRemindDays() != null ? warning.getCustomRemindDays() : 3).atStartOfDay());
            warning.setSecondRemindTime(warning.getStageDeadlineDate().minusDays(1).atStartOfDay());
        }
        
        // 生成预警描述
        generateWarningDescription(warning);
        
        return warningMapper.insert(warning) > 0;
    }
    
    @Override
    @Transactional
    public boolean updateWarning(AssetDeadlineWarning warning) {
        warning.setUpdateTime(LocalDateTime.now());
        
        // 重新计算剩余天数和预警级别
        warning.calculateRemainingDays();
        warning.setWarningLevel(warning.calculateWarningLevel());
        
        return warningMapper.updateById(warning) > 0;
    }
    
    @Override
    @Transactional
    public boolean handleWarning(Long warningId, String action, Long handlerId, String remark) {
        AssetDeadlineWarning warning = warningMapper.selectById(warningId);
        if (warning == null) {
            return false;
        }
        
        warning.setHandlerId(handlerId);
        warning.setHandleRemark(remark);
        warning.setHandleTime(LocalDateTime.now());
        warning.setUpdateTime(LocalDateTime.now());
        
        if ("processing".equals(action)) {
            warning.setHandleStatus(AssetDeadlineWarning.HANDLE_PROCESSING);
        } else if ("completed".equals(action)) {
            warning.setHandleStatus(AssetDeadlineWarning.HANDLE_COMPLETED);
        } else if ("dismiss".equals(action)) {
            warning.setHandleStatus(AssetDeadlineWarning.HANDLE_DISMISSED);
        }
        
        return warningMapper.updateById(warning) > 0;
    }
    
    @Override
    public List<AssetDeadlineWarning> generateWarningsForAsset(CaseAsset asset) {
        List<AssetDeadlineWarning> warnings = new ArrayList<>();
        
        // 获取案件信息
        CaseInfo caseInfo = caseInfoMapper.selectById(asset.getCaseId());
        if (caseInfo == null) {
            return warnings;
        }
        
        // 根据财物状态确定当前阶段
        String currentStage = determineCurrentStage(asset);
        if (currentStage == null) {
            return warnings;
        }
        
        // 创建预警记录
        AssetDeadlineWarning warning = new AssetDeadlineWarning();
        warning.setAssetId(asset.getId());
        warning.setCaseId(asset.getCaseId());
        warning.setCaseNo(caseInfo.getCaseNo());
        warning.setCaseName(caseInfo.getCaseName());
        warning.setAssetName(asset.getAssetName());
        warning.setAssetType(asset.getAssetType());
        warning.setCurrentStage(currentStage);
        warning.setStageStartDate(asset.getSeizureDate() != null ? 
                asset.getSeizureDate().toLocalDate() : LocalDate.now());
        
        // 设置法定时限
        Integer legalDays = getLegalDeadlineDays(currentStage);
        warning.setLegalDeadlineDays(legalDays);
        
        // 计算截止日期
        LocalDate startDate = asset.getSeizureDate() != null ? 
                asset.getSeizureDate().toLocalDate() : LocalDate.now();
        warning.setStageDeadlineDate(startDate.plusDays(legalDays));
        
        // 设置下一步操作建议
        String nextStage = getNextStage(currentStage, asset.getStatus());
        warning.setNextStage(nextStage);
        warning.setNextOperation(getNextOperationSuggestion(currentStage, nextStage));
        
        // 设置法律依据
        warning.setLegalBasis(getLegalBasis(currentStage));
        
        // 设置预警类型
        warning.setWarningType(AssetDeadlineWarning.TYPE_DEADLINE_REMINDER);
        
        // 设置承办人自定义的提前提醒天数
        if (asset.getReleaseDate() == null) {
            // 如果财物还未被处理，使用默认天数
            warning.setCustomRemindDays(3);
        } else {
            // 如果财物已有预定处理日期，计算提前天数
            long daysUntilRelease = ChronoUnit.DAYS.between(LocalDate.now(), asset.getReleaseDate().toLocalDate());
            warning.setCustomRemindDays((int) Math.max(3, daysUntilRelease / 3));
        }
        
        // 创建预警
        if (createWarning(warning)) {
            warnings.add(warning);
        }
        
        // 如果有保管期限届满风险，生成额外预警
        if (asset.getReleaseDate() != null) {
            AssetDeadlineWarning custodyWarning = generateCustodyExpireWarning(asset, caseInfo);
            if (custodyWarning != null) {
                warnings.add(custodyWarning);
            }
        }
        
        return warnings;
    }
    
    @Override
    @Transactional
    public int batchGenerateWarnings() {
        int count = 0;
        
        // 获取所有处于查封、扣押、冻结状态的财物
        List<String> activeStatuses = Arrays.asList("frozen", "seized");
        for (String status : activeStatuses) {
            LambdaQueryWrapper<CaseAsset> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(CaseAsset::getStatus, status);
            wrapper.eq(CaseAsset::getDeleted, 0);
            
            List<CaseAsset> assets = assetMapper.selectList(wrapper);
            for (CaseAsset asset : assets) {
                List<AssetDeadlineWarning> warnings = generateWarningsForAsset(asset);
                count += warnings.size();
            }
        }
        
        return count;
    }
    
    @Override
    public List<AssetDeadlineWarning> generateWarningsForCase(Long caseId) {
        List<AssetDeadlineWarning> allWarnings = new ArrayList<>();
        
        // 获取案件下所有财物
        List<CaseAsset> assets = assetMapper.selectByCaseId(caseId);
        
        for (CaseAsset asset : assets) {
            List<AssetDeadlineWarning> warnings = generateWarningsForAsset(asset);
            allWarnings.addAll(warnings);
        }
        
        return allWarnings;
    }
    
    @Override
    public int getPendingWarningsCount() {
        return warningMapper.countPendingWarnings();
    }
    
    @Override
    public List<AssetDeadlineWarning> getTodayReminders() {
        return warningMapper.selectTodayReminders();
    }
    
    @Override
    @Transactional
    public boolean setCustomRemindDays(Long assetId, Integer days) {
        LambdaQueryWrapper<AssetDeadlineWarning> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AssetDeadlineWarning::getAssetId, assetId);
        wrapper.eq(AssetDeadlineWarning::getDeleted, 0);
        
        List<AssetDeadlineWarning> warnings = warningMapper.selectList(wrapper);
        for (AssetDeadlineWarning warning : warnings) {
            warning.setCustomRemindDays(days);
            warning.setUpdateTime(LocalDateTime.now());
            
            // 重新计算提醒时间
            if (warning.getStageDeadlineDate() != null) {
                warning.setFirstRemindTime(warning.getStageDeadlineDate().minusDays(days).atStartOfDay());
                warning.setSecondRemindTime(warning.getStageDeadlineDate().minusDays(1).atStartOfDay());
            }
            
            warningMapper.updateById(warning);
        }
        
        return true;
    }
    
    @Override
    public List<AssetDeadlineWarning> getWarningsByUserId(Long userId) {
        return warningMapper.selectByCreateUserId(userId);
    }
    
    @Override
    @Transactional
    public boolean deleteWarning(Long warningId) {
        return warningMapper.deleteById(warningId) > 0;
    }
    
    @Override
    public List<AssetDeadlineWarning> getWarningsByCaseIdAndStage(Long caseId, String stage) {
        return warningMapper.selectByCaseIdAndStage(caseId, stage);
    }
    
    @Override
    @Transactional
    public boolean updateWarningStatus(Long warningId, String status) {
        AssetDeadlineWarning warning = warningMapper.selectById(warningId);
        if (warning == null) {
            return false;
        }
        
        warning.setWarningStatus(status);
        warning.setUpdateTime(LocalDateTime.now());
        
        // 如果超期，更新为超期状态
        if (warning.getRemainingDays() != null && warning.getRemainingDays() < 0) {
            warning.setWarningStatus(AssetDeadlineWarning.STATUS_OVERDUE);
        } else if (warning.getRemainingDays() != null && warning.getRemainingDays() <= 3) {
            warning.setWarningStatus(AssetDeadlineWarning.STATUS_URGENT);
        } else if (warning.getRemainingDays() != null && warning.getRemainingDays() <= 7) {
            warning.setWarningStatus(AssetDeadlineWarning.STATUS_WARNING);
        }
        
        return warningMapper.updateById(warning) > 0;
    }
    
    @Override
    public String getNextOperationSuggestion(String currentStage, String nextStage) {
        Map<String, String> suggestions = NEXT_OPERATION_SUGGESTIONS.get(currentStage);
        if (suggestions != null && suggestions.containsKey(nextStage)) {
            return suggestions.get(nextStage);
        }
        
        // 默认建议
        switch (currentStage) {
            case AssetDeadlineWarning.STAGE_SEIZURE:
                return "请根据案件进展，及时办理扣押或解封手续";
            case AssetDeadlineWarning.STAGE_DETAIN:
                return "请根据案件判决结果，及时办理财物处理手续";
            case AssetDeadlineWarning.STAGE_FREEZE:
                return "请关注冻结期限，及时办理续冻或解冻手续";
            case AssetDeadlineWarning.STAGE_FORFEIT:
                return "请依法办理财物上缴国库或销毁手续";
            default:
                return "请按程序规定办理相关手续";
        }
    }
    
    @Override
    public Integer getLegalDeadlineDays(String stage) {
        return LEGAL_DEADLINE_DAYS.getOrDefault(stage, 30);
    }
    
    @Override
    public Map<String, Object> getCaseAssetWarningOverview(Long caseId) {
        Map<String, Object> overview = new HashMap<>();
        
        // 获取案件下所有预警
        List<AssetDeadlineWarning> warnings = getWarningsByCaseId(caseId);
        
        // 统计各风险等级数量
        int highRisk = 0, mediumRisk = 0, lowRisk = 0;
        int pending = 0, overdue = 0;
        
        for (AssetDeadlineWarning warning : warnings) {
            String level = warning.getWarningLevel();
            if (AssetDeadlineWarning.LEVEL_HIGH.equals(level)) {
                highRisk++;
            } else if (AssetDeadlineWarning.LEVEL_MEDIUM.equals(level)) {
                mediumRisk++;
            } else if (AssetDeadlineWarning.LEVEL_LOW.equals(level)) {
                lowRisk++;
            }
            
            if (AssetDeadlineWarning.HANDLE_PENDING.equals(warning.getHandleStatus())) {
                pending++;
            }
            
            if (warning.isOverdue()) {
                overdue++;
            }
        }
        
        overview.put("highRiskCount", highRisk);
        overview.put("mediumRiskCount", mediumRisk);
        overview.put("lowRiskCount", lowRisk);
        overview.put("pendingCount", pending);
        overview.put("overdueCount", overdue);
        overview.put("totalCount", warnings.size());
        
        // 获取财物统计
        List<CaseAsset> assets = assetMapper.selectByCaseId(caseId);
        BigDecimal totalValue = BigDecimal.ZERO;
        for (CaseAsset asset : assets) {
            if (asset.getActualValue() != null) {
                totalValue = totalValue.add(asset.getActualValue());
            }
        }
        overview.put("totalAssetCount", assets.size());
        overview.put("totalAssetValue", totalValue);
        
        return overview;
    }
    
    // ==================== 私有辅助方法 ====================
    
    /**
     * 根据财物状态确定当前流程阶段
     */
    private String determineCurrentStage(CaseAsset asset) {
        if (asset == null || asset.getStatus() == null) {
            return null;
        }
        
        switch (asset.getStatus()) {
            case "frozen":
                return AssetDeadlineWarning.STAGE_FREEZE;
            case "seized":
                return AssetDeadlineWarning.STAGE_DETAIN;
            case "forfeited":
                return AssetDeadlineWarning.STAGE_FORFEIT;
            case "returned":
                return AssetDeadlineWarning.STAGE_RETURN;
            default:
                return null;
        }
    }
    
    /**
     * 根据当前阶段和目标状态确定下一步阶段
     */
    private String getNextStage(String currentStage, String targetStatus) {
        switch (currentStage) {
            case AssetDeadlineWarning.STAGE_SEIZURE:
                if ("seized".equals(targetStatus)) {
                    return AssetDeadlineWarning.STAGE_DETAIN;
                } else if ("returned".equals(targetStatus)) {
                    return AssetDeadlineWarning.STAGE_RETURN;
                }
                break;
            case AssetDeadlineWarning.STAGE_DETAIN:
                if ("forfeited".equals(targetStatus)) {
                    return AssetDeadlineWarning.STAGE_FORFEIT;
                } else if ("returned".equals(targetStatus)) {
                    return AssetDeadlineWarning.STAGE_RETURN;
                }
                break;
            case AssetDeadlineWarning.STAGE_FREEZE:
                if ("returned".equals(targetStatus)) {
                    return AssetDeadlineWarning.STAGE_RETURN;
                } else if ("forfeited".equals(targetStatus)) {
                    return AssetDeadlineWarning.STAGE_FORFEIT;
                }
                break;
        }
        return null;
    }
    
    /**
     * 获取法律依据
     */
    private String getLegalBasis(String stage) {
        switch (stage) {
            case AssetDeadlineWarning.STAGE_SEIZURE:
                return "《中华人民共和国刑事诉讼法》第一百四十一条";
            case AssetDeadlineWarning.STAGE_DETAIN:
                return "《中华人民共和国刑事诉讼法》第一百四十二条";
            case AssetDeadlineWarning.STAGE_FREEZE:
                return "《中华人民共和国刑事诉讼法》第一百四十四条";
            case AssetDeadlineWarning.STAGE_FORFEIT:
                return "《中华人民共和国刑法》第六十四条";
            case AssetDeadlineWarning.STAGE_RETURN:
                return "《中华人民共和国刑事诉讼法》第一百四十五条";
            case AssetDeadlineWarning.STAGE_DESTROY:
                return "《公安机关办理刑事案件程序规定》第二百三十条";
            default:
                return "相关法律法规";
        }
    }
    
    /**
     * 生成保管期限届满预警
     */
    private AssetDeadlineWarning generateCustodyExpireWarning(CaseAsset asset, CaseInfo caseInfo) {
        if (asset.getReleaseDate() == null) {
            return null;
        }
        
        LocalDate releaseDate = asset.getReleaseDate().toLocalDate();
        LocalDate today = LocalDate.now();
        
        // 如果距离保管期限届满还有7天以内
        long daysUntilRelease = ChronoUnit.DAYS.between(today, releaseDate);
        if (daysUntilRelease > 7 || daysUntilRelease < 0) {
            return null;
        }
        
        AssetDeadlineWarning warning = new AssetDeadlineWarning();
        warning.setAssetId(asset.getId());
        warning.setCaseId(asset.getCaseId());
        warning.setCaseNo(caseInfo.getCaseNo());
        warning.setCaseName(caseInfo.getCaseName());
        warning.setAssetName(asset.getAssetName());
        warning.setAssetType(asset.getAssetType());
        warning.setCurrentStage(determineCurrentStage(asset));
        warning.setStageStartDate(today);
        warning.setStageDeadlineDate(releaseDate);
        warning.setLegalDeadlineDays((int) daysUntilRelease);
        warning.setRemainingDays((int) daysUntilRelease);
        warning.setWarningType(AssetDeadlineWarning.TYPE_CUSTODY_EXPIRE);
        warning.setWarningDescription("涉案财物" + asset.getAssetName() + "保管期限即将届满，请及时处理");
        warning.setWarningLevel(daysUntilRelease <= 3 ? AssetDeadlineWarning.LEVEL_HIGH : AssetDeadlineWarning.LEVEL_MEDIUM);
        warning.setWarningStatus(AssetDeadlineWarning.STATUS_WARNING);
        warning.setHandleStatus(AssetDeadlineWarning.HANDLE_PENDING);
        warning.setWarningTime(LocalDateTime.now());
        warning.setCreateTime(LocalDateTime.now());
        warning.setCustomRemindDays(3);
        warning.setSuggestion("请在保管期限届满前完成财物的下一步处理：返还当事人、依法没收或移交相关部门");
        warning.setConfidence(95);
        
        return warning;
    }
    
    /**
     * 生成预警描述
     */
    private void generateWarningDescription(AssetDeadlineWarning warning) {
        if (warning.getRemainingDays() == null) {
            warning.setWarningDescription(String.format("%s（%s）期限预警：需要关注财物处理时限", 
                    warning.getAssetName(), warning.getCurrentStage()));
            return;
        }
        
        String stageName = getStageName(warning.getCurrentStage());
        String deadlineInfo = "";
        
        if (warning.getRemainingDays() < 0) {
            deadlineInfo = String.format("已超期%d天，请立即处理", Math.abs(warning.getRemainingDays()));
            warning.setWarningReason("涉案财物已超期未处理，可能影响案件合规性");
        } else if (warning.getRemainingDays() == 0) {
            deadlineInfo = "今日为最后期限，请立即处理";
            warning.setWarningReason("涉案财物处理期限今日届满");
        } else {
            deadlineInfo = String.format("剩余%d天，请及时处理", warning.getRemainingDays());
            warning.setWarningReason("涉案财物处理期限临近，请按期完成处理");
        }
        
        warning.setWarningDescription(String.format("%s（%s）期限：%s", 
                warning.getAssetName(), stageName, deadlineInfo));
        
        // 生成处理建议
        warning.setSuggestion(generateSuggestion(warning));
        
        // 计算AI置信度
        warning.setConfidence(calculateConfidence(warning));
    }
    
    /**
     * 获取阶段中文名称
     */
    private String getStageName(String stage) {
        if (stage == null) return "未知";
        switch (stage) {
            case AssetDeadlineWarning.STAGE_SEIZURE: return "查封";
            case AssetDeadlineWarning.STAGE_DETAIN: return "扣押";
            case AssetDeadlineWarning.STAGE_FREEZE: return "冻结";
            case AssetDeadlineWarning.STAGE_FORFEIT: return "没收";
            case AssetDeadlineWarning.STAGE_RETURN: return "返还";
            case AssetDeadlineWarning.STAGE_DESTROY: return "销毁";
            default: return stage;
        }
    }
    
    /**
     * 生成处理建议
     */
    private String generateSuggestion(AssetDeadlineWarning warning) {
        String stage = warning.getCurrentStage();
        String nextStage = warning.getNextStage();
        
        if (warning.getRemainingDays() != null && warning.getRemainingDays() < 0) {
            return "该财物已超期，请立即查阅《刑事诉讼法》相关规定，尽快完成法定处理程序，避免程序违规";
        }
        
        String baseSuggestion = getNextOperationSuggestion(stage, nextStage);
        
        if (warning.getRemainingDays() != null && warning.getRemainingDays() <= 3) {
            return baseSuggestion + "（紧急）";
        }
        
        return baseSuggestion;
    }
    
    /**
     * 计算AI置信度
     */
    private Integer calculateConfidence(AssetDeadlineWarning warning) {
        if (warning.getRemainingDays() == null) {
            return 70;
        }
        
        // 超期越久，置信度越高
        if (warning.getRemainingDays() < 0) {
            return Math.min(100, 85 + Math.min(15, Math.abs(warning.getRemainingDays())));
        }
        
        // 剩余天数越少，置信度越高
        if (warning.getRemainingDays() <= 3) {
            return 95;
        } else if (warning.getRemainingDays() <= 7) {
            return 85;
        } else {
            return 75;
        }
    }
}
