package com.legal.government.service.crawl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.legal.government.entity.crawl.CaseDocumentSpec;
import com.legal.government.entity.crawl.CrawlTaskLog;

import java.util.List;

/**
 * 案件文档规范爬取服务接口
 */
public interface CaseDocumentSpecService extends IService<CaseDocumentSpec> {

    /**
     * 爬取文档规范详情页
     *
     * @param url 详情页URL
     * @return 爬取结果
     */
    CrawlResult crawlDocumentSpec(String url);

    /**
     * 批量爬取文档规范列表
     *
     * @param listUrl 列表页URL
     * @param maxPages 最大页数
     * @return 爬取结果统计
     */
    CrawlResult crawlDocumentSpecList(String listUrl, int maxPages);

    /**
     * 根据文书编码查询
     */
    CaseDocumentSpec findByDocumentCode(String documentCode);

    /**
     * 根据文书类别查询
     */
    List<CaseDocumentSpec> findByCategory(String category);

    /**
     * 根据适用阶段查询
     */
    List<CaseDocumentSpec> findByApplicableStage(String stage);

    /**
     * 分页查询
     */
    IPage<CaseDocumentSpec> pageQuery(IPage<CaseDocumentSpec> page, CaseDocumentSpec query);

    /**
     * 批量插入或更新
     */
    int upsertBatch(List<CaseDocumentSpec> list);

    /**
     * 手动触发爬取
     */
    CrawlResult manualCrawl(String sourceName);

    /**
     * 获取文档规范树结构
     */
    List<DocumentSpecTree> getDocumentSpecTree();

    /**
     * 文档规范树结构
     */
    class DocumentSpecTree {
        private String category;
        private String categoryName;
        private List<CaseDocumentSpec> documents;

        public DocumentSpecTree() {}

        public DocumentSpecTree(String category, String categoryName, List<CaseDocumentSpec> documents) {
            this.category = category;
            this.categoryName = categoryName;
            this.documents = documents;
        }

        public String getCategory() { return category; }
        public void setCategory(String category) { this.category = category; }
        public String getCategoryName() { return categoryName; }
        public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
        public List<CaseDocumentSpec> getDocuments() { return documents; }
        public void setDocuments(List<CaseDocumentSpec> documents) { this.documents = documents; }
    }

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
