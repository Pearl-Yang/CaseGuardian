package com.legal.government.service.crawl;

import com.legal.government.entity.crawl.CrawlTaskLog;
import com.legal.government.entity.crawl.CrawlSourceConfig;

import java.util.List;

/**
 * 爬虫任务调度服务接口
 */
public interface CrawlSchedulerService {

    /**
     * 执行所有待执行的爬取任务
     *
     * @return 执行结果统计
     */
    SchedulerResult executeAllScheduledTasks();

    /**
     * 执行指定数据源的爬取任务
     *
     * @param sourceName 数据源名称
     * @return 执行结果
     */
    SchedulerResult executeTask(String sourceName);

    /**
     * 触发法律法规爬取
     */
    SchedulerResult triggerRegulationCrawl(String sourceName);

    /**
     * 触发典型案例爬取
     */
    SchedulerResult triggerCaseCrawl(String sourceName);

    /**
     * 触发工作规范爬取
     */
    SchedulerResult triggerSpecCrawl(String sourceName);

    /**
     * 触发综合爬取（所有类型）
     */
    SchedulerResult triggerComprehensiveCrawl();

    /**
     * 获取所有数据源配置
     */
    List<CrawlSourceConfig> getAllSourceConfigs();

    /**
     * 启用/禁用数据源
     */
    boolean toggleSourceActive(Long sourceId, boolean active);

    /**
     * 更新数据源配置
     */
    boolean updateSourceConfig(CrawlSourceConfig config);

    /**
     * 获取任务执行日志
     */
    List<CrawlTaskLog> getTaskLogs(String taskType, int limit);

    /**
     * 获取最近执行结果统计
     */
    TaskStatistics getRecentStatistics(int hours);

    /**
     * 调度执行结果
     */
    class SchedulerResult {
        private boolean success;
        private String message;
        private int totalTasks;
        private int successTasks;
        private int failedTasks;
        private java.util.Map<String, Object> details;

        public SchedulerResult() {}

        public SchedulerResult(boolean success, String message) {
            this.success = success;
            this.message = message;
        }

        public boolean isSuccess() { return success; }
        public void setSuccess(boolean success) { this.success = success; }
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
        public int getTotalTasks() { return totalTasks; }
        public void setTotalTasks(int totalTasks) { this.totalTasks = totalTasks; }
        public int getSuccessTasks() { return successTasks; }
        public void setSuccessTasks(int successTasks) { this.successTasks = successTasks; }
        public int getFailedTasks() { return failedTasks; }
        public void setFailedTasks(int failedTasks) { this.failedTasks = failedTasks; }
        public java.util.Map<String, Object> getDetails() { return details; }
        public void setDetails(java.util.Map<String, Object> details) { this.details = details; }
    }

    /**
     * 任务统计
     */
    class TaskStatistics {
        private int totalExecutions;
        private int successCount;
        private int failCount;
        private double successRate;
        private java.util.Map<String, Long> typeDistribution;

        public TaskStatistics() {}

        public int getTotalExecutions() { return totalExecutions; }
        public void setTotalExecutions(int totalExecutions) { this.totalExecutions = totalExecutions; }
        public int getSuccessCount() { return successCount; }
        public void setSuccessCount(int successCount) { this.successCount = successCount; }
        public int getFailCount() { return failCount; }
        public void setFailCount(int failCount) { this.failCount = failCount; }
        public double getSuccessRate() { return successRate; }
        public void setSuccessRate(double successRate) { this.successRate = successRate; }
        public java.util.Map<String, Long> getTypeDistribution() { return typeDistribution; }
        public void setTypeDistribution(java.util.Map<String, Long> typeDistribution) { this.typeDistribution = typeDistribution; }
    }
}
