package com.legal.government.service.crawl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.legal.government.entity.crawl.ProcuratorialWorkSpec;
import com.legal.government.entity.crawl.CrawlTaskLog;

import java.util.List;

/**
 * 检察院工作规范爬取服务接口
 */
public interface ProcuratorialWorkSpecService extends IService<ProcuratorialWorkSpec> {

    /**
     * 爬取工作规范详情页
     *
     * @param url 详情页URL
     * @return 爬取结果
     */
    CrawlResult crawlWorkSpec(String url);

    /**
     * 批量爬取工作规范列表
     *
     * @param listUrl 列表页URL
     * @param maxPages 最大页数
     * @return 爬取结果统计
     */
    CrawlResult crawlWorkSpecList(String listUrl, int maxPages);

    /**
     * 根据规范编码查询
     */
    ProcuratorialWorkSpec findBySpecCode(String specCode);

    /**
     * 根据规范类型查询
     */
    List<ProcuratorialWorkSpec> findBySpecType(String specType);

    /**
     * 根据业务类别查询
     */
    List<ProcuratorialWorkSpec> findByCategory(String category);

    /**
     * 根据适用部门查询
     */
    List<ProcuratorialWorkSpec> findByDepartment(String department);

    /**
     * 分页查询
     */
    IPage<ProcuratorialWorkSpec> pageQuery(IPage<ProcuratorialWorkSpec> page, ProcuratorialWorkSpec query);

    /**
     * 批量插入或更新
     */
    int upsertBatch(List<ProcuratorialWorkSpec> list);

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
