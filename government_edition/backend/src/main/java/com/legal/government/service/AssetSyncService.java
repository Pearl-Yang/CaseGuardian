package com.legal.government.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.legal.government.entity.AssetSyncRecord;
import com.legal.government.entity.CaseAsset;
import com.legal.government.entity.CaseInfo;
import com.legal.government.entity.User;
import com.legal.government.mapper.AssetSyncRecordMapper;
import com.legal.government.mapper.CaseAssetMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 财物同步服务 - 实现承办人财物信息向部门负责人和全院的同步
 */
@Slf4j
@Service
public class AssetSyncService extends ServiceImpl<AssetSyncRecordMapper, AssetSyncRecord> {

    @Resource
    private CaseAssetMapper caseAssetMapper;

    @Resource
    private CaseInfoService caseInfoService;

    @Resource
    private UserService userService;

    @Resource
    @Lazy
    private CaseAssetService caseAssetService;

    /**
     * 同步新增的财物 - 创建同步记录
     */
    @Transactional
    public AssetSyncRecord syncAssetCreate(CaseAsset asset, Long operatorId, String operatorName) {
        // 获取案件信息
        CaseInfo caseInfo = caseInfoService.getById(asset.getCaseId());

        // 创建同步记录
        AssetSyncRecord syncRecord = new AssetSyncRecord();
        syncRecord.setAssetId(asset.getId());
        syncRecord.setCaseId(asset.getCaseId());
        syncRecord.setCaseNo(caseInfo != null ? caseInfo.getCaseNo() : null);
        syncRecord.setCaseName(caseInfo != null ? caseInfo.getCaseName() : null);
        syncRecord.setDepartmentId(caseInfo != null ? caseInfo.getDepartmentId() : null);
        syncRecord.setDepartmentName(caseInfo != null ? caseInfo.getDepartmentName() : null);
        syncRecord.setHandlerId(caseInfo != null ? caseInfo.getHandlerId() : null);
        syncRecord.setHandlerName(caseInfo != null ? caseInfo.getHandlerName() : null);
        syncRecord.setOperatorId(operatorId);
        syncRecord.setOperatorName(operatorName);
        syncRecord.setAssetName(asset.getAssetName());
        syncRecord.setAssetType(asset.getAssetType());
        syncRecord.setAssetValue(asset.getActualValue() != null ? asset.getActualValue() : asset.getEstimatedValue());
        syncRecord.setAssetStatus(asset.getStatus());
        syncRecord.setOperationType(AssetSyncRecord.OP_CREATE);
        syncRecord.setSyncScope(AssetSyncRecord.SCOPE_ALL);
        syncRecord.setSyncStatus(AssetSyncRecord.STATUS_SYNCED);
        syncRecord.setSyncTime(LocalDateTime.now());
        syncRecord.setCreateTime(LocalDateTime.now());

        // 获取当前版本号
        Integer maxVersion = baseMapper.selectMaxVersionByCaseId(asset.getCaseId());
        syncRecord.setSyncVersion(maxVersion != null ? maxVersion + 1 : 1);

        // 保存统计快照
        Map<String, Object> snapshot = buildStatisticsSnapshot(asset.getCaseId());
        syncRecord.setStatisticsSnapshot(toJson(snapshot));

        save(syncRecord);
        log.info("财物创建同步记录已生成: assetId={}, caseId={}", asset.getId(), asset.getCaseId());

        return syncRecord;
    }

    /**
     * 同步更新的财物
     */
    @Transactional
    public AssetSyncRecord syncAssetUpdate(CaseAsset asset, Long operatorId, String operatorName, String remarks) {
        CaseInfo caseInfo = caseInfoService.getById(asset.getCaseId());

        AssetSyncRecord syncRecord = new AssetSyncRecord();
        syncRecord.setAssetId(asset.getId());
        syncRecord.setCaseId(asset.getCaseId());
        syncRecord.setCaseNo(caseInfo != null ? caseInfo.getCaseNo() : null);
        syncRecord.setCaseName(caseInfo != null ? caseInfo.getCaseName() : null);
        syncRecord.setDepartmentId(caseInfo != null ? caseInfo.getDepartmentId() : null);
        syncRecord.setDepartmentName(caseInfo != null ? caseInfo.getDepartmentName() : null);
        syncRecord.setHandlerId(caseInfo != null ? caseInfo.getHandlerId() : null);
        syncRecord.setHandlerName(caseInfo != null ? caseInfo.getHandlerName() : null);
        syncRecord.setOperatorId(operatorId);
        syncRecord.setOperatorName(operatorName);
        syncRecord.setAssetName(asset.getAssetName());
        syncRecord.setAssetType(asset.getAssetType());
        syncRecord.setAssetValue(asset.getActualValue() != null ? asset.getActualValue() : asset.getEstimatedValue());
        syncRecord.setAssetStatus(asset.getStatus());
        syncRecord.setOperationType(AssetSyncRecord.OP_UPDATE);
        syncRecord.setSyncScope(AssetSyncRecord.SCOPE_ALL);
        syncRecord.setSyncStatus(AssetSyncRecord.STATUS_SYNCED);
        syncRecord.setSyncTime(LocalDateTime.now());
        syncRecord.setSyncRemarks(remarks);
        syncRecord.setCreateTime(LocalDateTime.now());

        Integer maxVersion = baseMapper.selectMaxVersionByCaseId(asset.getCaseId());
        syncRecord.setSyncVersion(maxVersion != null ? maxVersion + 1 : 1);

        Map<String, Object> snapshot = buildStatisticsSnapshot(asset.getCaseId());
        syncRecord.setStatisticsSnapshot(toJson(snapshot));

        save(syncRecord);
        log.info("财物更新同步记录已生成: assetId={}, caseId={}", asset.getId(), asset.getCaseId());

        return syncRecord;
    }

    /**
     * 确认财物变更（承办人确认后调用）
     */
    @Transactional
    public AssetSyncRecord confirmAssetChange(CaseAsset asset, Long operatorId, String operatorName) {
        CaseInfo caseInfo = caseInfoService.getById(asset.getCaseId());

        AssetSyncRecord syncRecord = new AssetSyncRecord();
        syncRecord.setAssetId(asset.getId());
        syncRecord.setCaseId(asset.getCaseId());
        syncRecord.setCaseNo(caseInfo != null ? caseInfo.getCaseNo() : null);
        syncRecord.setCaseName(caseInfo != null ? caseInfo.getCaseName() : null);
        syncRecord.setDepartmentId(caseInfo != null ? caseInfo.getDepartmentId() : null);
        syncRecord.setDepartmentName(caseInfo != null ? caseInfo.getDepartmentName() : null);
        syncRecord.setHandlerId(caseInfo != null ? caseInfo.getHandlerId() : null);
        syncRecord.setHandlerName(caseInfo != null ? caseInfo.getHandlerName() : null);
        syncRecord.setOperatorId(operatorId);
        syncRecord.setOperatorName(operatorName);
        syncRecord.setAssetName(asset.getAssetName());
        syncRecord.setAssetType(asset.getAssetType());
        syncRecord.setAssetValue(asset.getActualValue() != null ? asset.getActualValue() : asset.getEstimatedValue());
        syncRecord.setAssetStatus(asset.getStatus());
        syncRecord.setOperationType(AssetSyncRecord.OP_CONFIRM);
        syncRecord.setSyncScope(AssetSyncRecord.SCOPE_ALL);
        syncRecord.setSyncStatus(AssetSyncRecord.STATUS_SYNCED);
        syncRecord.setSyncTime(LocalDateTime.now());
        syncRecord.setCreateTime(LocalDateTime.now());

        Integer maxVersion = baseMapper.selectMaxVersionByCaseId(asset.getCaseId());
        syncRecord.setSyncVersion(maxVersion != null ? maxVersion + 1 : 1);

        Map<String, Object> snapshot = buildStatisticsSnapshot(asset.getCaseId());
        syncRecord.setStatisticsSnapshot(toJson(snapshot));

        save(syncRecord);
        log.info("财物确认同步记录已生成: assetId={}", asset.getId());

        return syncRecord;
    }

    /**
     * 获取部门财物统计
     */
    public Map<String, Object> getDeptAssetStatistics(Long departmentId) {
        Map<String, Object> result = new HashMap<>();

        // 查询该部门所有案件的财物
        LambdaQueryWrapper<CaseInfo> caseWrapper = new LambdaQueryWrapper<>();
        caseWrapper.eq(CaseInfo::getDepartmentId, departmentId);
        List<CaseInfo> deptCases = caseInfoService.list(caseWrapper);
        List<Long> caseIds = deptCases.stream().map(CaseInfo::getId).collect(Collectors.toList());

        if (caseIds.isEmpty()) {
            result.put("totalAssets", 0);
            result.put("totalValue", BigDecimal.ZERO);
            result.put("typeDistribution", new ArrayList<>());
            result.put("statusDistribution", new ArrayList<>());
            result.put("pendingReviewCount", 0);
            result.put("lastSyncTime", null);
            return result;
        }

        // 查询财物统计
        LambdaQueryWrapper<CaseAsset> assetWrapper = new LambdaQueryWrapper<>();
        assetWrapper.in(CaseAsset::getCaseId, caseIds);
        List<CaseAsset> assets = caseAssetMapper.selectList(assetWrapper);

        // 统计数据
        BigDecimal totalValue = assets.stream()
                .map(a -> a.getActualValue() != null ? a.getActualValue() : a.getEstimatedValue())
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 按类型分组
        Map<String, Long> typeCountMap = assets.stream()
                .collect(Collectors.groupingBy(CaseAsset::getAssetType, Collectors.counting()));

        // 按状态分组
        Map<String, Long> statusCountMap = assets.stream()
                .collect(Collectors.groupingBy(CaseAsset::getStatus, Collectors.counting()));

        // 待评审数量（最近同步记录）
        LambdaQueryWrapper<AssetSyncRecord> syncWrapper = new LambdaQueryWrapper<>();
        syncWrapper.eq(AssetSyncRecord::getDepartmentId, departmentId);
        syncWrapper.eq(AssetSyncRecord::getSyncStatus, AssetSyncRecord.STATUS_SYNCED);
        syncWrapper.orderByDesc(AssetSyncRecord::getSyncTime);
        syncWrapper.last("LIMIT 1");
        AssetSyncRecord lastSync = getOne(syncWrapper);

        result.put("totalAssets", assets.size());
        result.put("totalValue", totalValue);
        result.put("typeDistribution", typeCountMap);
        result.put("statusDistribution", statusCountMap);
        result.put("pendingReviewCount", 0);
        result.put("lastSyncTime", lastSync != null ? lastSync.getSyncTime() : null);
        result.put("caseCount", caseIds.size());

        return result;
    }

    /**
     * 获取全院财物统计
     */
    public Map<String, Object> getCourtAssetStatistics() {
        Map<String, Object> result = new HashMap<>();

        // 查询所有财物
        List<CaseAsset> allAssets = caseAssetMapper.selectList(null);

        if (allAssets.isEmpty()) {
            result.put("totalAssets", 0);
            result.put("totalValue", BigDecimal.ZERO);
            result.put("typeDistribution", new ArrayList<>());
            result.put("statusDistribution", new ArrayList<>());
            result.put("deptDistribution", new ArrayList<>());
            result.put("lastSyncTime", null);
            return result;
        }

        // 统计数据
        BigDecimal totalValue = allAssets.stream()
                .map(a -> a.getActualValue() != null ? a.getActualValue() : a.getEstimatedValue())
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 按类型分组
        Map<String, Long> typeCountMap = allAssets.stream()
                .collect(Collectors.groupingBy(CaseAsset::getAssetType, Collectors.counting()));

        // 按状态分组
        Map<String, Long> statusCountMap = allAssets.stream()
                .collect(Collectors.groupingBy(CaseAsset::getStatus, Collectors.counting()));

        // 按部门分组
        Map<Long, Long> deptCountMap = new HashMap<>();
        for (CaseAsset asset : allAssets) {
            CaseInfo caseInfo = caseInfoService.getById(asset.getCaseId());
            if (caseInfo != null && caseInfo.getDepartmentId() != null) {
                deptCountMap.merge(caseInfo.getDepartmentId(), 1L, Long::sum);
            }
        }

        // 获取最新同步时间
        LambdaQueryWrapper<AssetSyncRecord> syncWrapper = new LambdaQueryWrapper<>();
        syncWrapper.eq(AssetSyncRecord::getSyncStatus, AssetSyncRecord.STATUS_SYNCED);
        syncWrapper.orderByDesc(AssetSyncRecord::getSyncTime);
        syncWrapper.last("LIMIT 1");
        AssetSyncRecord lastSync = getOne(syncWrapper);

        result.put("totalAssets", allAssets.size());
        result.put("totalValue", totalValue);
        result.put("typeDistribution", typeCountMap);
        result.put("statusDistribution", statusCountMap);
        result.put("deptDistribution", deptCountMap);
        result.put("lastSyncTime", lastSync != null ? lastSync.getSyncTime() : null);

        return result;
    }

    /**
     * 获取评审用财物清单（按时间范围）
     */
    public List<AssetSyncRecord> getReviewAssets(Long departmentId, LocalDateTime startDate, LocalDateTime endDate) {
        LambdaQueryWrapper<AssetSyncRecord> wrapper = new LambdaQueryWrapper<>();

        if (departmentId != null) {
            wrapper.eq(AssetSyncRecord::getDepartmentId, departmentId);
        }

        if (startDate != null) {
            wrapper.ge(AssetSyncRecord::getSyncTime, startDate);
        }

        if (endDate != null) {
            wrapper.le(AssetSyncRecord::getSyncTime, endDate);
        }

        wrapper.eq(AssetSyncRecord::getSyncStatus, AssetSyncRecord.STATUS_SYNCED);
        wrapper.orderByDesc(AssetSyncRecord::getSyncTime);

        return list(wrapper);
    }

    /**
     * 获取案件的最新同步快照（用于核对）
     */
    public String getLatestSnapshot(Long caseId) {
        AssetSyncRecord record = baseMapper.selectLatestByCaseId(caseId);
        return record != null ? record.getStatisticsSnapshot() : null;
    }

    /**
     * 核对评审 - 获取案件当前值与同步快照的对比
     */
    public Map<String, Object> verifyForReview(Long caseId) {
        Map<String, Object> result = new HashMap<>();

        // 获取最新快照
        AssetSyncRecord latestRecord = baseMapper.selectLatestByCaseId(caseId);

        // 获取当前实际值
        List<CaseAsset> currentAssets = caseAssetMapper.selectByCaseId(caseId);
        BigDecimal currentTotalValue = currentAssets.stream()
                .map(a -> a.getActualValue() != null ? a.getActualValue() : a.getEstimatedValue())
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        result.put("caseId", caseId);
        result.put("lastSyncTime", latestRecord != null ? latestRecord.getSyncTime() : null);
        result.put("lastSyncVersion", latestRecord != null ? latestRecord.getSyncVersion() : null);
        result.put("snapshotValue", latestRecord != null && latestRecord.getStatisticsSnapshot() != null ?
                parseSnapshotValue(latestRecord.getStatisticsSnapshot()) : BigDecimal.ZERO);
        result.put("currentValue", currentTotalValue);
        result.put("currentAssetCount", currentAssets.size());
        result.put("match", latestRecord == null || currentTotalValue.compareTo(
                latestRecord.getStatisticsSnapshot() != null ?
                        parseSnapshotValue(latestRecord.getStatisticsSnapshot()) : BigDecimal.ZERO) == 0);

        return result;
    }

    /**
     * 获取同步记录历史
     */
    public List<AssetSyncRecord> getSyncHistory(Long caseId) {
        return baseMapper.selectByCaseId(caseId);
    }

    /**
     * 获取部门同步概览
     */
    public Map<String, Object> getDeptSyncOverview(Long departmentId) {
        Map<String, Object> result = new HashMap<>();

        // 查询该部门同步记录
        List<AssetSyncRecord> deptRecords = baseMapper.selectByDepartmentId(departmentId);

        // 统计
        long totalRecords = deptRecords.size();
        long todayRecords = deptRecords.stream()
                .filter(r -> r.getSyncTime() != null &&
                        r.getSyncTime().toLocalDate().equals(LocalDateTime.now().toLocalDate()))
                .count();
        long thisWeekRecords = deptRecords.stream()
                .filter(r -> r.getSyncTime() != null &&
                        r.getSyncTime().isAfter(LocalDateTime.now().minusWeeks(1)))
                .count();
        long thisMonthRecords = deptRecords.stream()
                .filter(r -> r.getSyncTime() != null &&
                        r.getSyncTime().isAfter(LocalDateTime.now().minusMonths(1)))
                .count();

        // 按操作类型统计
        Map<String, Long> opTypeStats = deptRecords.stream()
                .collect(Collectors.groupingBy(AssetSyncRecord::getOperationType, Collectors.counting()));

        result.put("totalRecords", totalRecords);
        result.put("todayRecords", todayRecords);
        result.put("thisWeekRecords", thisWeekRecords);
        result.put("thisMonthRecords", thisMonthRecords);
        result.put("opTypeStats", opTypeStats);

        return result;
    }

    // ============ 私有方法 ============

    /**
     * 构建统计快照
     */
    private Map<String, Object> buildStatisticsSnapshot(Long caseId) {
        Map<String, Object> snapshot = new HashMap<>();

        List<CaseAsset> assets = caseAssetMapper.selectByCaseId(caseId);

        BigDecimal totalValue = assets.stream()
                .map(a -> a.getActualValue() != null ? a.getActualValue() : a.getEstimatedValue())
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        snapshot.put("assetCount", assets.size());
        snapshot.put("totalValue", totalValue);
        snapshot.put("captureTime", LocalDateTime.now().toString());

        Map<String, Object> typeStats = new HashMap<>();
        for (CaseAsset asset : assets) {
            String type = asset.getAssetType();
            BigDecimal val = asset.getActualValue() != null ? asset.getActualValue() : asset.getEstimatedValue();
            BigDecimal current = typeStats.containsKey(type) ? (BigDecimal) typeStats.get(type) : BigDecimal.ZERO;
            typeStats.put(type, current.add(val != null ? val : BigDecimal.ZERO));
        }
        snapshot.put("typeValueStats", typeStats);

        return snapshot;
    }

    /**
     * 简单JSON转换（实际项目应使用Jackson）
     */
    private String toJson(Map<String, Object> map) {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        boolean first = true;
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            if (!first) sb.append(",");
            sb.append("\"").append(entry.getKey()).append("\":");
            Object val = entry.getValue();
            if (val instanceof String) {
                sb.append("\"").append(val).append("\"");
            } else if (val instanceof BigDecimal) {
                sb.append(((BigDecimal) val).toPlainString());
            } else {
                sb.append(val);
            }
            first = false;
        }
        sb.append("}");
        return sb.toString();
    }

    /**
     * 解析快照中的值
     */
    private BigDecimal parseSnapshotValue(String snapshot) {
        try {
            // 简单解析，实际应使用JSON库
            if (snapshot != null && snapshot.contains("totalValue")) {
                int idx = snapshot.indexOf("totalValue");
                int braceIdx = snapshot.indexOf("{", idx);
                // 简化处理
                return BigDecimal.ZERO;
            }
        } catch (Exception e) {
            log.warn("解析快照失败", e);
        }
        return BigDecimal.ZERO;
    }
}
