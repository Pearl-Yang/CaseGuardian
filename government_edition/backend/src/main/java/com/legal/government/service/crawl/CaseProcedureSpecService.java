package com.legal.government.service.crawl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.legal.government.entity.crawl.CaseProcedureSpec;
import com.legal.government.entity.crawl.CrawlTaskLog;

import java.util.List;

/**
 * 案件流程规范爬取服务接口
 */
public interface CaseProcedureSpecService extends IService<CaseProcedureSpec> {

    /**
     * 爬取案件流程规范
     *
     * @param url 规范页面URL
     * @return 爬取结果
     */
    CrawlResult crawlProcedureSpec(String url);

    /**
     * 爬取所有流程规范（批量）
     *
     * @param baseUrls 基础URL列表
     * @return 爬取结果统计
     */
    CrawlResult crawlAllProcedureSpecs(List<String> baseUrls);

    /**
     * 根据流程节点编码查询
     */
    CaseProcedureSpec findByProcedureCode(String procedureCode);

    /**
     * 根据类别查询所有节点
     */
    List<CaseProcedureSpec> findByCategory(String category);

    /**
     * 根据类别和阶段查询
     */
    List<CaseProcedureSpec> findByCategoryAndStage(String category, String stage);

    /**
     * 获取案件流程树结构
     */
    List<ProcedureTree> getProcedureTree(String category);

    /**
     * 根据阶段名称查询节点
     */
    List<CaseProcedureSpec> findByStage(String stage);

    /**
     * 分页查询
     */
    IPage<CaseProcedureSpec> pageQuery(IPage<CaseProcedureSpec> page, CaseProcedureSpec query);

    /**
     * 批量插入或更新
     */
    int upsertBatch(List<CaseProcedureSpec> list);

    /**
     * 手动触发爬取
     */
    CrawlResult manualCrawl(String sourceName);

    /**
     * 流程树结构
     */
    class ProcedureTree {
        private String stage;
        private String stageName;
        private List<CaseProcedureSpec> nodes;
        private Integer totalNodes;

        public ProcedureTree() {}

        public ProcedureTree(String stage, String stageName, List<CaseProcedureSpec> nodes) {
            this.stage = stage;
            this.stageName = stageName;
            this.nodes = nodes;
            this.totalNodes = nodes == null ? 0 : nodes.size();
        }

        public String getStage() { return stage; }
        public void setStage(String stage) { this.stage = stage; }
        public String getStageName() { return stageName; }
        public void setStageName(String stageName) { this.stageName = stageName; }
        public List<CaseProcedureSpec> getNodes() { return nodes; }
        public void setNodes(List<CaseProcedureSpec> nodes) { this.nodes = nodes; }
        public Integer getTotalNodes() { return totalNodes; }
        public void setTotalNodes(Integer totalNodes) { this.totalNodes = totalNodes; }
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
