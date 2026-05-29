package com.legal.government.service.crawl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.legal.government.entity.crawl.LegalRegulation;
import com.legal.government.entity.crawl.CrawlTaskLog;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 法律法规爬取服务接口
 */
public interface LegalRegulationService extends IService<LegalRegulation> {

    /**
     * 爬取指定URL的法律法规
     *
     * @param url 目标URL
     * @return 爬取结果统计
     */
    CrawlResult crawlRegulation(String url);

    /**
     * 爬取法律法规列表页
     *
     * @param listUrl 列表页URL
     * @param maxPages 最大爬取页数
     * @return 爬取结果统计
     */
    CrawlResult crawlRegulationList(String listUrl, int maxPages);

    /**
     * 根据标题查找
     */
    LegalRegulation findByTitle(String title);

    /**
     * 根据类型查询
     */
    List<LegalRegulation> findByType(String regulationType);

    /**
     * 分页查询
     */
    IPage<LegalRegulation> pageQuery(IPage<LegalRegulation> page, LegalRegulation query);

    /**
     * 全文搜索
     */
    List<LegalRegulation> fullTextSearch(String keyword, int limit);

    /**
     * 根据爬取时间范围查询
     */
    List<LegalRegulation> findByCrawlTimeRange(LocalDateTime start, LocalDateTime end);

    /**
     * 统计各类法规数量
     */
    java.util.Map<String, Long> countByType();

    /**
     * 获取爬取任务日志
     */
    List<CrawlTaskLog> getCrawlLogs(String taskType, int limit);

    /**
     * 手动触发爬取任务
     */
    CrawlResult manualCrawl(String sourceName);

    /**
     * 爬取结果统计类
     */
    class CrawlResult {
        private int total;
        private int success;
        private int failed;
        private int skipped;
        private String message;

        public CrawlResult() {}

        public CrawlResult(int total, int success, int failed, int skipped, String message) {
            this.total = total;
            this.success = success;
            this.failed = failed;
            this.skipped = skipped;
            this.message = message;
        }

        public int getTotal() { return total; }
        public void setTotal(int total) { this.total = total; }
        public int getSuccess() { return success; }
        public void setSuccess(int success) { this.success = success; }
        public int getFailed() { return failed; }
        public void setFailed(int failed) { this.failed = failed; }
        public int getSkipped() { return skipped; }
        public void setSkipped(int skipped) { this.skipped = skipped; }
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
    }
}
