package com.legal.government.controller;

import com.legal.government.entity.User;
import com.legal.government.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * 数据大屏控制器
 */
@RestController
@RequestMapping("/dashboard")
@CrossOrigin
public class DashboardController {

    @Resource
    private UserService userService;

    /**
     * 获取数据大屏概览统计（部门负责人视角）
     */
    @GetMapping("/overview")
    public ResponseEntity<Map<String, Object>> getOverview() {
        Map<String, Object> result = new HashMap<>();

        // 案件总数（从case_info表统计）
        // 这里需要从CaseInfoService获取，先简化处理
        long totalCases = 0;
        result.put("totalCases", totalCases);

        // 风险预警数（从warning表统计）
        long totalWarnings = 0;
        result.put("totalWarnings", totalWarnings);

        // 用户总数
        long totalUsers = userService.lambdaQuery()
                .eq(User::getDeleted, 0)
                .count();
        result.put("totalUsers", totalUsers);

        // 规则总数
        long totalRules = 0;
        result.put("totalRules", totalRules);

        // 今日新增案件
        result.put("todayNewCases", 0);

        // 待处理文书
        result.put("pendingDocuments", 0);

        // 今日预警
        result.put("todayWarnings", 0);

        return ResponseEntity.ok(result);
    }

    /**
     * 获取案件趋势数据（按月份）
     */
    @GetMapping("/case-trend")
    public ResponseEntity<Map<String, Object>> getCaseTrend() {
        Map<String, Object> result = new HashMap<>();

        // 模拟数据 - 实际应从数据库统计
        List<String> months = Arrays.asList("1月", "2月", "3月", "4月", "5月", "6月");
        List<Integer> newCases = Arrays.asList(120, 200, 150, 80, 70, 110);
        List<Integer> closedCases = Arrays.asList(100, 180, 130, 70, 60, 90);

        result.put("months", months);
        result.put("newCases", newCases);
        result.put("closedCases", closedCases);

        return ResponseEntity.ok(result);
    }

    /**
     * 获取案件类型分布
     */
    @GetMapping("/case-type-distribution")
    public ResponseEntity<List<Map<String, Object>>> getCaseTypeDistribution() {
        List<Map<String, Object>> data = new ArrayList<>();

        // 模拟数据 - 实际应从数据库统计
        Map<String, Object> item1 = new HashMap<>();
        item1.put("name", "刑事案件");
        item1.put("value", 1048);
        data.add(item1);

        Map<String, Object> item2 = new HashMap<>();
        item2.put("name", "民事案件");
        item2.put("value", 735);
        data.add(item2);

        Map<String, Object> item3 = new HashMap<>();
        item3.put("name", "行政案件");
        item3.put("value", 580);
        data.add(item3);

        Map<String, Object> item4 = new HashMap<>();
        item4.put("name", "执行案件");
        item4.put("value", 484);
        data.add(item4);

        return ResponseEntity.ok(data);
    }

    /**
     * 获取部门负责人专属数据
     */
    @GetMapping("/dept-head")
    public ResponseEntity<Map<String, Object>> getDeptHeadData() {
        Map<String, Object> result = new HashMap<>();

        // 各部门案件统计
        List<Map<String, Object>> deptCaseStats = new ArrayList<>();
        Map<String, Object> dept1 = new HashMap<>();
        dept1.put("department", "刑侦部");
        dept1.put("caseCount", 45);
        dept1.put("handlerCount", 12);
        dept1.put("completionRate", 78.5);
        deptCaseStats.add(dept1);

        Map<String, Object> dept2 = new HashMap<>();
        dept2.put("department", "民事部");
        dept2.put("caseCount", 38);
        dept2.put("handlerCount", 10);
        dept2.put("completionRate", 82.3);
        deptCaseStats.add(dept2);

        Map<String, Object> dept3 = new HashMap<>();
        dept3.put("department", "行政部");
        dept3.put("caseCount", 25);
        dept3.put("handlerCount", 6);
        dept3.put("completionRate", 91.2);
        deptCaseStats.add(dept3);

        result.put("deptCaseStats", deptCaseStats);

        // 用户统计
        List<Map<String, Object>> userStats = userService.countByDepartment();
        result.put("userStats", userStats);

        // 角色统计
        List<Map<String, Object>> roleStats = userService.countByRole();
        result.put("roleStats", roleStats);

        // 待处理事项
        Map<String, Object> pendingTasks = new HashMap<>();
        pendingTasks.put("pendingApproval", 15);
        pendingTasks.put("urgentCases", 8);
        pendingTasks.put("expiringAssets", 3);
        result.put("pendingTasks", pendingTasks);

        return ResponseEntity.ok(result);
    }

    /**
     * 获取案件受理人专属数据
     */
    @GetMapping("/case-handler")
    public ResponseEntity<Map<String, Object>> getCaseHandlerData() {
        Map<String, Object> result = new HashMap<>();

        // 我的案件统计
        Map<String, Object> myCaseStats = new HashMap<>();
        myCaseStats.put("totalCases", 28);
        myCaseStats.put("processing", 12);
        myCaseStats.put("pending", 8);
        myCaseStats.put("completed", 8);
        result.put("myCaseStats", myCaseStats);

        // 今日任务
        Map<String, Object> todayTasks = new HashMap<>();
        todayTasks.put("newCases", 3);
        todayTasks.put("deadlineDocuments", 2);
        todayTasks.put("meetings", 1);
        result.put("todayTasks", todayTasks);

        // 待办文书
        List<Map<String, Object>> pendingDocuments = new ArrayList<>();
        Map<String, Object> doc1 = new HashMap<>();
        doc1.put("type", "起诉状");
        doc1.put("caseName", "张三诉李四合同纠纷");
        doc1.put("deadline", "2024-06-15");
        doc1.put("status", "待审核");
        pendingDocuments.add(doc1);

        Map<String, Object> doc2 = new HashMap<>();
        doc2.put("type", "证据清单");
        doc2.put("caseName", "王五交通事故案");
        doc2.put("deadline", "2024-06-12");
        doc2.put("status", "待完善");
        pendingDocuments.add(doc2);

        result.put("pendingDocuments", pendingDocuments);

        // 最近活动
        List<Map<String, Object>> recentActivities = new ArrayList<>();
        Map<String, Object> act1 = new HashMap<>();
        act1.put("time", "2024-06-10 10:30");
        act1.put("action", "上传了证据材料");
        act1.put("caseName", "张三诉李四合同纠纷");
        recentActivities.add(act1);

        Map<String, Object> act2 = new HashMap<>();
        act2.put("time", "2024-06-10 09:15");
        act2.put("action", "完成了起诉状编写");
        act2.put("caseName", "王五交通事故案");
        recentActivities.add(act2);

        result.put("recentActivities", recentActivities);

        return ResponseEntity.ok(result);
    }

    /**
     * 获取文件管理统计数据
     */
    @GetMapping("/document-stats")
    public ResponseEntity<Map<String, Object>> getDocumentStats() {
        Map<String, Object> result = new HashMap<>();

        // 文档类型统计
        List<Map<String, Object>> typeStats = new ArrayList<>();
        Map<String, Object> type1 = new HashMap<>();
        type1.put("type", "起诉状");
        type1.put("count", 156);
        typeStats.add(type1);

        Map<String, Object> type2 = new HashMap<>();
        type2.put("type", "答辩状");
        type2.put("count", 98);
        typeStats.add(type2);

        Map<String, Object> type3 = new HashMap<>();
        type3.put("type", "证据材料");
        type3.put("count", 234);
        typeStats.add(type3);

        Map<String, Object> type4 = new HashMap<>();
        type4.put("type", "判决书");
        type4.put("count", 87);
        typeStats.add(type4);

        result.put("typeStats", typeStats);

        // 文档状态统计
        Map<String, Object> statusStats = new HashMap<>();
        statusStats.put("draft", 45);
        statusStats.put("pending", 23);
        statusStats.put("approved", 189);
        result.put("statusStats", statusStats);

        return ResponseEntity.ok(result);
    }

    /**
     * 获取财物统计（案件级别）
     */
    @GetMapping("/asset-stats")
    public ResponseEntity<Map<String, Object>> getAssetStats(@RequestParam Long caseId) {
        Map<String, Object> result = new HashMap<>();

        // 财物类型分布
        List<Map<String, Object>> typeDist = new ArrayList<>();
        Map<String, Object> t1 = new HashMap<>();
        t1.put("type", "资金");
        t1.put("count", 12);
        t1.put("value", 156000.00);
        typeDist.add(t1);

        Map<String, Object> t2 = new HashMap<>();
        t2.put("type", "房产");
        t2.put("count", 2);
        t2.put("value", 2500000.00);
        typeDist.add(t2);

        Map<String, Object> t3 = new HashMap<>();
        t3.put("type", "车辆");
        t3.put("count", 3);
        t3.put("value", 450000.00);
        typeDist.add(t3);

        result.put("typeDistribution", typeDist);

        // 财物状态统计
        Map<String, Object> statusStats = new HashMap<>();
        statusStats.put("frozen", 8);
        statusStats.put("seized", 5);
        statusStats.put("returned", 3);
        statusStats.put("other", 1);
        result.put("statusStats", statusStats);

        // 总价值
        result.put("totalValue", new BigDecimal("3105000.00"));

        return ResponseEntity.ok(result);
    }

    /**
     * 获取实时数据（WebSocket或轮询）
     */
    @GetMapping("/real-time")
    public ResponseEntity<Map<String, Object>> getRealTimeData() {
        Map<String, Object> result = new HashMap<>();

        // 实时案件数量
        result.put("currentProcessingCases", 156);

        // 实时预警数
        result.put("currentWarnings", 12);

        // 在线用户数
        result.put("onlineUsers", 48);

        // 今日新增
        result.put("todayCreated", 23);

        // 今日完成
        result.put("todayCompleted", 18);

        // 更新时间
        result.put("updateTime", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));

        return ResponseEntity.ok(result);
    }
}
