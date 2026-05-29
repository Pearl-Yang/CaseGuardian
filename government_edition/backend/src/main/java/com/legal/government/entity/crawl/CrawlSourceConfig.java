package com.legal.government.entity.crawl;

import com.baomidou.mybatisplus.annotation.*;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Crawl source config entity
 */
@TableName("crawl_source_config")
public class CrawlSourceConfig {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("source_name")
    private String sourceName;

    @TableField("base_url")
    private String baseUrl;

    @TableField("source_type")
    private String sourceType;

    @TableField("crawl_strategy")
    private String crawlStrategy;

    @TableField("page_pattern")
    private String pagePattern;

    @TableField("list_selector")
    private String listSelector;

    @TableField("detail_selectors")
    private String detailSelectors;

    @TableField("encoding")
    private String encoding;

    @TableField("crawl_interval_hours")
    private Integer crawlIntervalHours;

    @TableField("last_crawl_time")
    private LocalDateTime lastCrawlTime;

    @TableField("next_crawl_time")
    private LocalDateTime nextCrawlTime;

    @TableField("is_active")
    private Integer isActive;

    @TableField("max_pages")
    private Integer maxPages;

    @TableField("timeout_ms")
    private Integer timeoutMs;

    @TableField("retry_times")
    private Integer retryTimes;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSourceName() {
        return sourceName;
    }

    public void setSourceName(String sourceName) {
        this.sourceName = sourceName;
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public String getSourceType() {
        return sourceType;
    }

    public void setSourceType(String sourceType) {
        this.sourceType = sourceType;
    }

    public String getCrawlStrategy() {
        return crawlStrategy;
    }

    public void setCrawlStrategy(String crawlStrategy) {
        this.crawlStrategy = crawlStrategy;
    }

    public String getPagePattern() {
        return pagePattern;
    }

    public void setPagePattern(String pagePattern) {
        this.pagePattern = pagePattern;
    }

    public String getListSelector() {
        return listSelector;
    }

    public void setListSelector(String listSelector) {
        this.listSelector = listSelector;
    }

    public String getDetailSelectors() {
        return detailSelectors;
    }

    public void setDetailSelectors(String detailSelectors) {
        this.detailSelectors = detailSelectors;
    }

    public String getEncoding() {
        return encoding;
    }

    public void setEncoding(String encoding) {
        this.encoding = encoding;
    }

    public Integer getCrawlIntervalHours() {
        return crawlIntervalHours;
    }

    public void setCrawlIntervalHours(Integer crawlIntervalHours) {
        this.crawlIntervalHours = crawlIntervalHours;
    }

    public LocalDateTime getLastCrawlTime() {
        return lastCrawlTime;
    }

    public void setLastCrawlTime(LocalDateTime lastCrawlTime) {
        this.lastCrawlTime = lastCrawlTime;
    }

    public LocalDateTime getNextCrawlTime() {
        return nextCrawlTime;
    }

    public void setNextCrawlTime(LocalDateTime nextCrawlTime) {
        this.nextCrawlTime = nextCrawlTime;
    }

    public Integer getIsActive() {
        return isActive;
    }

    public void setIsActive(Integer isActive) {
        this.isActive = isActive;
    }

    public Integer getMaxPages() {
        return maxPages;
    }

    public void setMaxPages(Integer maxPages) {
        this.maxPages = maxPages;
    }

    public Integer getTimeoutMs() {
        return timeoutMs;
    }

    public void setTimeoutMs(Integer timeoutMs) {
        this.timeoutMs = timeoutMs;
    }

    public Integer getRetryTimes() {
        return retryTimes;
    }

    public void setRetryTimes(Integer retryTimes) {
        this.retryTimes = retryTimes;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    public LocalDateTime getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(LocalDateTime updateTime) {
        this.updateTime = updateTime;
    }

    @Override
    public String toString() {
        return "CrawlSourceConfig{" +
                "id=" + id +
                ", sourceName='" + sourceName + '\'' +
                ", baseUrl='" + baseUrl + '\'' +
                ", sourceType='" + sourceType + '\'' +
                ", crawlStrategy='" + crawlStrategy + '\'' +
                ", pagePattern='" + pagePattern + '\'' +
                ", encoding='" + encoding + '\'' +
                ", crawlIntervalHours=" + crawlIntervalHours +
                ", lastCrawlTime=" + lastCrawlTime +
                ", nextCrawlTime=" + nextCrawlTime +
                ", isActive=" + isActive +
                ", maxPages=" + maxPages +
                ", timeoutMs=" + timeoutMs +
                ", retryTimes=" + retryTimes +
                ", createTime=" + createTime +
                ", updateTime=" + updateTime +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CrawlSourceConfig that = (CrawlSourceConfig) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
