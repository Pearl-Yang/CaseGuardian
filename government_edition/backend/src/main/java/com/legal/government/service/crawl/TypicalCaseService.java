package com.legal.government.service.crawl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.legal.government.entity.crawl.TypicalCase;
import com.legal.government.entity.crawl.CrawlTaskLog;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 典型案例爬取服务接口
 */
public interface TypicalCaseService extends IService<TypicalCase> {

    /**
     * 爬取典型案例详情页
     *
     * @param url 详情页URL
     * @return 爬取结果
     */
    CrawlResult crawlCaseDetail(String url);

    /**
     * 爬取典型案例列表
     *
     * @param listUrl 列表页URL
     * @param maxPages 最大页数
     * @return 爬取结果统计
     */
    CrawlResult crawlCaseList(String listUrl, int maxPages);

    /**
     * 根据案件编号查询
     */
    TypicalCase findByCaseNo(String caseNo);

    /**
     * 根据案件类型查询
     */
    List<TypicalCase> findByCaseType(String caseType);

    /**
     * 分页查询
     */
    IPage<TypicalCase> pageQuery(IPage<TypicalCase> page, TypicalCase query);

    /**
     * 全文搜索
     */
    List<TypicalCase> fullTextSearch(String keyword, int limit);

    /**
     * 根据发布日期范围查询
     */
    List<TypicalCase> findByPublishDateRange(java.util.Date start, java.util.Date end);

    /**
     * 根据发布时间和类型查询
     */
    List<TypicalCase> findByTypeAndDate(String caseType, java.util.Date start, java.util.Date end);

    /**
     * 统计各类案例数量
     */
    java.util.Map<String, Long> countByCaseType();

    /**
     * 获取最近爬取的案例
     */
    List<TypicalCase> findRecentCrawled(LocalDateTime since, int limit);

    /**
     * 手动触发爬取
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
