package com.legal.government.service;

import com.legal.government.entity.AssetDeadlineWarning;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 涉案财物期限预警定时任务服务
 * 实现自动扫描和消息提醒功能，支持离线或在线全时段监控
 */
@Service
public class AssetDeadlineWarningScheduler {
    
    private static final Logger logger = LoggerFactory.getLogger(AssetDeadlineWarningScheduler.class);
    
    private final AssetDeadlineWarningService warningService;
    
    public AssetDeadlineWarningScheduler(AssetDeadlineWarningService warningService) {
        this.warningService = warningService;
    }
    
    /**
     * 每日凌晨2点执行：批量扫描所有涉案财物，生成预警
     * 支持全天候离线监控
     */
    @Scheduled(cron = "0 0 2 * * ?")
    public void dailyScanAndGenerateWarnings() {
        logger.info("【定时任务】开始执行每日涉案财物预警扫描...");
        long startTime = System.currentTimeMillis();
        
        try {
            int count = warningService.batchGenerateWarnings();
            long elapsed = System.currentTimeMillis() - startTime;
            logger.info("【定时任务】每日预警扫描完成，生成 {} 条预警，耗时 {} ms", count, elapsed);
        } catch (Exception e) {
            logger.error("【定时任务】每日预警扫描失败", e);
        }
    }
    
    /**
     * 每小时执行：检查即将到期的预警，更新状态
     * 适用于在线模式，实时监控期限变化
     */
    @Scheduled(cron = "0 0 * * * ?")
    public void hourlyCheckExpiringWarnings() {
        logger.debug("【定时任务】开始检查即将到期预警...");
        
        try {
            // 检查超期的预警
            List<AssetDeadlineWarning> overdueWarnings = warningService.getOverdueWarnings();
            for (AssetDeadlineWarning warning : overdueWarnings) {
                warningService.updateWarningStatus(warning.getId(), AssetDeadlineWarning.STATUS_OVERDUE);
            }
            
            // 检查紧急预警（剩余1天内）
            List<AssetDeadlineWarning> urgentWarnings = warningService.getExpiringWarnings(1);
            for (AssetDeadlineWarning warning : urgentWarnings) {
                if (AssetDeadlineWarning.STATUS_NORMAL.equals(warning.getWarningStatus()) ||
                    AssetDeadlineWarning.STATUS_WARNING.equals(warning.getWarningStatus())) {
                    warningService.updateWarningStatus(warning.getId(), AssetDeadlineWarning.STATUS_URGENT);
                }
            }
            
            // 检查预警中的预警（剩余7天内）
            List<AssetDeadlineWarning> warningStatusWarnings = warningService.getExpiringWarnings(7);
            for (AssetDeadlineWarning warning : warningStatusWarnings) {
                if (AssetDeadlineWarning.STATUS_NORMAL.equals(warning.getWarningStatus())) {
                    warningService.updateWarningStatus(warning.getId(), AssetDeadlineWarning.STATUS_WARNING);
                }
            }
            
            logger.debug("【定时任务】预警状态检查完成");
        } catch (Exception e) {
            logger.error("【定时任务】预警状态检查失败", e);
        }
    }
    
    /**
     * 每日早9点执行：发送今日提醒消息
     * 离线或在线模式下的主动消息推送
     */
    @Scheduled(cron = "0 0 9 * * ?")
    public void sendDailyReminders() {
        logger.info("【定时任务】开始发送今日预警提醒...");
        
        try {
            List<AssetDeadlineWarning> todayReminders = warningService.getTodayReminders();
            if (todayReminders != null && !todayReminders.isEmpty()) {
                logger.info("【定时任务】今日需要发送 {} 条提醒", todayReminders.size());
                
                // 遍历发送消息（实际项目中应该调用消息服务发送通知）
                for (AssetDeadlineWarning reminder : todayReminders) {
                    sendReminderNotification(reminder);
                }
            } else {
                logger.info("【定时任务】今日无需要发送的提醒");
            }
        } catch (Exception e) {
            logger.error("【定时任务】发送提醒失败", e);
        }
    }
    
    /**
     * 每30分钟执行：检查是否有需要立即处理的预警
     * 高频监控模式，适用于在线场景
     */
    @Scheduled(cron = "0 */30 * * * ?")
    public void checkUrgentWarnings() {
        logger.debug("【定时任务】检查紧急预警...");
        
        try {
            // 获取所有待处理的紧急预警
            List<AssetDeadlineWarning> urgentWarnings = warningService.getExpiringWarnings(1);
            int urgentCount = 0;
            
            for (AssetDeadlineWarning warning : urgentWarnings) {
                if (AssetDeadlineWarning.HANDLE_PENDING.equals(warning.getHandleStatus())) {
                    urgentCount++;
                    // 发送紧急通知（实际项目中应该调用消息服务）
                    sendUrgentNotification(warning);
                }
            }
            
            if (urgentCount > 0) {
                logger.info("【定时任务】发现 {} 条紧急预警已发送通知", urgentCount);
            }
        } catch (Exception e) {
            logger.error("【定时任务】检查紧急预警失败", e);
        }
    }
    
    /**
     * 发送提醒通知
     * 实际项目中应该集成消息推送服务（如WebSocket、短信、邮件等）
     */
    private void sendReminderNotification(AssetDeadlineWarning warning) {
        logger.info("【消息推送】发送提醒通知 - 案件: {}, 财物: {}, 剩余: {} 天",
                warning.getCaseNo(), warning.getAssetName(), warning.getRemainingDays());
        
        // TODO: 实际实现消息推送逻辑
        // 1. WebSocket推送
        // 2. 站内信通知
        // 3. 短信通知（可选）
        // 4. 邮件通知（可选）
    }
    
    /**
     * 发送紧急通知
     * 实际项目中应该集成消息推送服务
     */
    private void sendUrgentNotification(AssetDeadlineWarning warning) {
        logger.warn("【紧急通知】发送紧急预警 - 案件: {}, 财物: {}, 剩余: {} 天",
                warning.getCaseNo(), warning.getAssetName(), warning.getRemainingDays());
        
        // TODO: 实际实现消息推送逻辑
        // 1. 优先级更高的推送方式
        // 2. 可能需要多次提醒
    }
    
    /**
     * 手动触发的全量扫描（供管理员调用）
     */
    public int manualFullScan() {
        logger.info("【手动触发】开始执行全量预警扫描...");
        return warningService.batchGenerateWarnings();
    }
    
    /**
     * 根据案件ID手动触发扫描
     */
    public List<AssetDeadlineWarning> manualScanByCase(Long caseId) {
        logger.info("【手动触发】开始执行案件 {} 的预警扫描...", caseId);
        return warningService.generateWarningsForCase(caseId);
    }
}
