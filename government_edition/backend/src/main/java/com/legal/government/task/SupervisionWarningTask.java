package com.legal.government.task;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.legal.government.entity.*;
import com.legal.government.mapper.*;
import com.legal.government.service.SupervisionCaseService;
import com.legal.government.service.WarningLevelCalculator;
import com.legal.government.websocket.WebSocketPushService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;

/**
 * 协同监督定时任务
 * 定时计算预警状态、推送提醒、同步数据
 */
@Component
public class SupervisionWarningTask {

    private static final Logger log = LoggerFactory.getLogger(SupervisionWarningTask.class);

    @Autowired
    private SupervisionCaseMapper supervisionCaseMapper;

    @Autowired
    private SupervisionStageNodeMapper stageNodeMapper;

    @Autowired
    private WarningLevelCalculator warningLevelCalculator;

    @Autowired
    private WebSocketPushService webSocketPushService;

    @Autowired
    private MessagePushMapper messagePushMapper;

    @Autowired
    private TodoItemMapper todoItemMapper;

    @Autowired
    private UserMapper userMapper;

    // 预警阈值（天）
    private static final int RED_WARNING_DAYS = 3;
    private static final int ORANGE_WARNING_DAYS = 7;
    private static final int YELLOW_WARNING_DAYS = 14;

    /**
     * 每天早上8点执行 - 计算所有案件的预警状态
     */
    @Scheduled(cron = "0 0 8 * * ?")
    @Transactional
    public void calculateAllWarningLevels() {
        log.info("开始执行预警状态计算任务...");

        List<SupervisionCase> allCases = supervisionCaseMapper.selectList(
                new LambdaQueryWrapper<SupervisionCase>()
                        .eq(SupervisionCase::getDeleted, 0)
                        .ne(SupervisionCase::getOverallStatus, SupervisionCase.STATUS_OVERDUE)
        );

        int processedCount = 0;
        int warningChangedCount = 0;

        for (SupervisionCase supervisionCase : allCases) {
            String oldWarningLevel = supervisionCase.getWarningLevel();
            String newWarningLevel = calculateAndUpdateCaseWarning(supervisionCase);

            if (!Objects.equals(oldWarningLevel, newWarningLevel)) {
                warningChangedCount++;

                // 预警级别变化时推送通知
                if (webSocketPushService.isUserOnline(supervisionCase.getHandlerId())) {
                    webSocketPushService.pushWarningAlert(
                            supervisionCase.getHandlerId(),
                            supervisionCase,
                            newWarningLevel,
                            supervisionCase.getWarningReasons()
                    );
                }
            }

            processedCount++;
        }

        log.info("预警状态计算完成，共处理 {} 个案件，{} 个案件的预警级别发生变化", processedCount, warningChangedCount);
    }

    /**
     * 每30分钟执行 - 检查即将超期的案件
     */
    @Scheduled(cron = "0 0/30 * * * ?")
    @Transactional
    public void checkExpiringCases() {
        log.info("开始检查即将超期案件...");

        LocalDate today = LocalDate.now();
        LocalDate redDeadline = today.plusDays(RED_WARNING_DAYS);
        LocalDate orangeDeadline = today.plusDays(ORANGE_WARNING_DAYS);
        LocalDate yellowDeadline = today.plusDays(YELLOW_WARNING_DAYS);

        List<SupervisionCase> allCases = supervisionCaseMapper.selectList(
                new LambdaQueryWrapper<SupervisionCase>()
                        .eq(SupervisionCase::getDeleted, 0)
                        .ne(SupervisionCase::getOverallStatus, SupervisionCase.STATUS_OVERDUE)
        );

        int alertCount = 0;

        for (SupervisionCase supervisionCase : allCases) {
            // 检查公安侦查期限
            checkAndAlertDeadline(supervisionCase, today, redDeadline, orangeDeadline, yellowDeadline);
            alertCount++;
        }

        log.info("超期检查完成，共检查 {} 个案件", alertCount);
    }

    /**
     * 每天早上9点执行 - 发送预警统计日报
     */
    @Scheduled(cron = "0 0 9 * * ?")
    @Transactional
    public void sendDailyWarningReport() {
        log.info("开始生成预警日报...");

        // 获取统计数据
        Map<String, Object> stats = new HashMap<>();

        // 统计各预警级别数量
        long greenCount = supervisionCaseMapper.selectCount(
                new LambdaQueryWrapper<SupervisionCase>()
                        .eq(SupervisionCase::getDeleted, 0)
                        .eq(SupervisionCase::getWarningLevel, SupervisionCase.WARNING_GREEN)
        );

        long yellowCount = supervisionCaseMapper.selectCount(
                new LambdaQueryWrapper<SupervisionCase>()
                        .eq(SupervisionCase::getDeleted, 0)
                        .eq(SupervisionCase::getWarningLevel, SupervisionCase.WARNING_YELLOW)
        );

        long orangeCount = supervisionCaseMapper.selectCount(
                new LambdaQueryWrapper<SupervisionCase>()
                        .eq(SupervisionCase::getDeleted, 0)
                        .eq(SupervisionCase::getWarningLevel, SupervisionCase.WARNING_ORANGE)
        );

        long redCount = supervisionCaseMapper.selectCount(
                new LambdaQueryWrapper<SupervisionCase>()
                        .eq(SupervisionCase::getDeleted, 0)
                        .eq(SupervisionCase::getWarningLevel, SupervisionCase.WARNING_RED)
        );

        stats.put("greenCount", greenCount);
        stats.put("yellowCount", yellowCount);
        stats.put("orangeCount", orangeCount);
        stats.put("redCount", redCount);
        stats.put("reportDate", LocalDate.now());

        // 获取红色预警案件列表
        List<SupervisionCase> redCases = supervisionCaseMapper.selectWarningCases().stream()
                .filter(c -> SupervisionCase.WARNING_RED.equals(c.getWarningLevel()))
                .toList();

        stats.put("redCases", redCases);

        // 推送给案件管理部门
        List<User> caseManagers = userMapper.selectList(
                new LambdaQueryWrapper<User>()
                        .eq(User::getRole, "CASE_MANAGER")
                        .eq(User::getStatus, User.STATUS_ACTIVE)
        );

        for (User manager : caseManagers) {
            webSocketPushService.pushSystemNotification(
                    manager.getId(),
                    "协同监督预警日报",
                    String.format("今日预警统计：正常 %d 件，关注 %d 件，警告 %d 件，危急 %d 件",
                            greenCount, yellowCount, orangeCount, redCount)
            );
        }

        log.info("预警日报生成完成，绿色:{}，黄色:{}，橙色:{}，红色:{}", greenCount, yellowCount, orangeCount, redCount);
    }

    /**
     * 每周一早上9点执行 - 发送预警周报
     */
    @Scheduled(cron = "0 0 9 ? * MON")
    @Transactional
    public void sendWeeklyWarningReport() {
        log.info("开始生成预警周报...");

        Map<String, Object> weekStats = new HashMap<>();
        weekStats.put("reportDate", LocalDate.now());
        weekStats.put("reportType", "WEEKLY");

        // 统计本周超期案件数
        LocalDate weekStart = LocalDate.now().minusDays(7);
        List<SupervisionCase> overdueCases = supervisionCaseMapper.selectList(
                new LambdaQueryWrapper<SupervisionCase>()
                        .eq(SupervisionCase::getDeleted, 0)
                        .eq(SupervisionCase::getOverallStatus, SupervisionCase.STATUS_OVERDUE)
        );

        weekStats.put("overdueCases", overdueCases.size());

        // 广播周报
        webSocketPushService.broadcastSystemNotification(
                "协同监督预警周报",
                String.format("本周超期案件数：%d 件，请各承办人及时处理。", overdueCases.size())
        );

        log.info("预警周报生成完成");
    }

    /**
     * 计算并更新案件预警状态
     */
    private String calculateAndUpdateCaseWarning(SupervisionCase supervisionCase) {
        List<SupervisionStageNode> nodes = stageNodeMapper.selectBySupervisionCaseId(supervisionCase.getId());

        String highestWarning = SupervisionCase.WARNING_GREEN;
        List<String> warningReasons = new ArrayList<>();

        for (SupervisionStageNode node : nodes) {
            if (SupervisionStageNode.STATUS_COMPLETED.equals(node.getStatus())) {
                continue;
            }

            String nodeWarning = calculateNodeWarning(node);
            node.setWarningLevel(nodeWarning);

            if (compareWarning(nodeWarning, highestWarning) > 0) {
                highestWarning = nodeWarning;
            }

            if (!SupervisionStageNode.WARNING_GREEN.equals(nodeWarning)) {
                String reason = warningLevelCalculator.generateWarningReason(
                        node.getNodeName(),
                        node.getScheduledEndDate(),
                        LocalDate.now()
                );
                if (reason != null) {
                    warningReasons.add(reason);
                }
            }

            // 更新节点预警状态
            node.setRemainingDays((int) warningLevelCalculator.calculateRemainingDays(
                    node.getScheduledEndDate(), LocalDate.now()));
            node.setUpdateTime(LocalDateTime.now());
            stageNodeMapper.updateById(node);
        }

        // 计算进度
        updateCaseProgress(supervisionCase, nodes);

        // 更新案件预警状态
        supervisionCase.setWarningLevel(highestWarning);
        supervisionCase.setWarningReasons(warningReasons.isEmpty() ? null : String.join("; ", warningReasons));
        supervisionCase.setLastWarningTime(LocalDateTime.now());

        // 设置整体状态
        supervisionCase.setOverallStatus(switch (highestWarning) {
            case SupervisionCase.WARNING_RED -> SupervisionCase.STATUS_OVERDUE;
            case SupervisionCase.WARNING_ORANGE -> SupervisionCase.STATUS_WARNING;
            case SupervisionCase.WARNING_YELLOW -> SupervisionCase.STATUS_ATTENTION;
            default -> SupervisionCase.STATUS_NORMAL;
        });

        supervisionCase.setUpdateTime(LocalDateTime.now());
        supervisionCaseMapper.updateById(supervisionCase);

        return highestWarning;
    }

    /**
     * 计算节点预警级别
     */
    private String calculateNodeWarning(SupervisionStageNode node) {
        if (node.getScheduledEndDate() == null) {
            return SupervisionStageNode.WARNING_GREEN;
        }

        long remainingDays = ChronoUnit.DAYS.between(LocalDate.now(), node.getScheduledEndDate());

        if (remainingDays < 0) {
            return SupervisionStageNode.WARNING_RED;
        } else if (remainingDays <= RED_WARNING_DAYS) {
            return SupervisionStageNode.WARNING_RED;
        } else if (remainingDays <= ORANGE_WARNING_DAYS) {
            return SupervisionStageNode.WARNING_ORANGE;
        } else if (remainingDays <= YELLOW_WARNING_DAYS) {
            return SupervisionStageNode.WARNING_YELLOW;
        }

        return SupervisionStageNode.WARNING_GREEN;
    }

    /**
     * 更新案件进度
     */
    private void updateCaseProgress(SupervisionCase supervisionCase, List<SupervisionStageNode> nodes) {
        // 公安阶段进度
        List<SupervisionStageNode> policeNodes = nodes.stream()
                .filter(n -> SupervisionStageNode.STAGE_TYPE_POLICE.equals(n.getStageType()))
                .toList();
        supervisionCase.setPoliceProgress(calculateStageProgress(policeNodes));

        // 检察院阶段进度
        List<SupervisionStageNode> prosecutionNodes = nodes.stream()
                .filter(n -> SupervisionStageNode.STAGE_TYPE_PROSECUTION.equals(n.getStageType()))
                .toList();
        supervisionCase.setProsecutionProgress(calculateStageProgress(prosecutionNodes));

        // 法院阶段进度
        List<SupervisionStageNode> courtNodes = nodes.stream()
                .filter(n -> SupervisionStageNode.STAGE_TYPE_TRIAL.equals(n.getStageType()))
                .toList();
        supervisionCase.setCourtProgress(calculateStageProgress(courtNodes));
    }

    /**
     * 计算阶段进度
     */
    private int calculateStageProgress(List<SupervisionStageNode> nodes) {
        if (nodes.isEmpty()) {
            return 0;
        }

        long completedCount = nodes.stream()
                .filter(n -> SupervisionStageNode.STATUS_COMPLETED.equals(n.getStatus()))
                .count();

        return (int) ((double) completedCount / nodes.size() * 100);
    }

    /**
     * 检查并发送超期提醒
     */
    private void checkAndAlertDeadline(SupervisionCase supervisionCase, LocalDate today,
                                       LocalDate redDeadline, LocalDate orangeDeadline, LocalDate yellowDeadline) {
        // 检查公安侦查期限
        if (supervisionCase.getPoliceInvestigationEndDate() != null
                && !SupervisionStageNode.STATUS_COMPLETED.equals(supervisionCase.getPoliceStatus())) {

            LocalDate deadline = supervisionCase.getPoliceInvestigationEndDate();
            long remainingDays = ChronoUnit.DAYS.between(today, deadline);

            if (remainingDays <= YELLOW_WARNING_DAYS && remainingDays > ORANGE_WARNING_DAYS) {
                // 黄色预警 - 创建或更新待办
                createOrUpdateDeadlineTodo(supervisionCase, "公安侦查", remainingDays, "YELLOW");
            } else if (remainingDays <= ORANGE_WARNING_DAYS && remainingDays > RED_WARNING_DAYS) {
                // 橙色预警 - 推送提醒
                createOrUpdateDeadlineTodo(supervisionCase, "公安侦查", remainingDays, "ORANGE");
                pushAlertToUser(supervisionCase, "公安侦查", remainingDays);
            } else if (remainingDays <= RED_WARNING_DAYS) {
                // 红色预警 - 紧急推送
                createOrUpdateDeadlineTodo(supervisionCase, "公安侦查", remainingDays, "RED");
                pushAlertToUser(supervisionCase, "公安侦查", remainingDays);
                sendUrgentAlert(supervisionCase, "公安侦查");
            }
        }

        // 检查检察院审查起诉期限
        if (supervisionCase.getProsecutionProsecutionDeadline() != null
                && !SupervisionStageNode.STATUS_COMPLETED.equals(supervisionCase.getProsecutionStatus())) {

            LocalDate deadline = supervisionCase.getProsecutionProsecutionDeadline();
            long remainingDays = ChronoUnit.DAYS.between(today, deadline);

            if (remainingDays <= RED_WARNING_DAYS) {
                createOrUpdateDeadlineTodo(supervisionCase, "审查起诉", remainingDays, "RED");
                pushAlertToUser(supervisionCase, "审查起诉", remainingDays);
            } else if (remainingDays <= ORANGE_WARNING_DAYS) {
                createOrUpdateDeadlineTodo(supervisionCase, "审查起诉", remainingDays, "ORANGE");
                pushAlertToUser(supervisionCase, "审查起诉", remainingDays);
            }
        }

        // 检查法院审理期限
        if (supervisionCase.getCourtTrialDeadline() != null
                && !SupervisionStageNode.STATUS_COMPLETED.equals(supervisionCase.getCourtStatus())) {

            LocalDate deadline = supervisionCase.getCourtTrialDeadline();
            long remainingDays = ChronoUnit.DAYS.between(today, deadline);

            if (remainingDays <= RED_WARNING_DAYS) {
                createOrUpdateDeadlineTodo(supervisionCase, "法院审理", remainingDays, "RED");
                pushAlertToUser(supervisionCase, "法院审理", remainingDays);
                sendUrgentAlert(supervisionCase, "法院审理");
            } else if (remainingDays <= ORANGE_WARNING_DAYS) {
                createOrUpdateDeadlineTodo(supervisionCase, "法院审理", remainingDays, "ORANGE");
                pushAlertToUser(supervisionCase, "法院审理", remainingDays);
            }
        }
    }

    /**
     * 创建或更新超期待办
     */
    private void createOrUpdateDeadlineTodo(SupervisionCase supervisionCase, String stageName,
                                            long remainingDays, String priority) {
        // 检查是否已存在相关待办
        LambdaQueryWrapper<TodoItem> wrapper = new LambdaQueryWrapper<TodoItem>()
                .eq(TodoItem::getCaseId, supervisionCase.getCaseId())
                .like(TodoItem::getTitle, stageName)
                .eq(TodoItem::getStatus, TodoItem.STATUS_TODO);

        List<TodoItem> existingTodos = todoItemMapper.selectList(wrapper);

        if (existingTodos.isEmpty()) {
            TodoItem todo = new TodoItem();
            todo.setTitle("【" + priority + "预警】案件 " + supervisionCase.getCaseNo() + " " + stageName + " 即将到期");
            todo.setContent("案件 " + supervisionCase.getCaseNo() + " (" + supervisionCase.getCaseName() + ") 的" + stageName + "期限"
                    + (remainingDays <= 0 ? "已超期" : "还有 " + remainingDays + " 天到期"));
            todo.setTodoType("DEADLINE_WARNING");
            todo.setCaseId(supervisionCase.getCaseId());
            todo.setCaseNo(supervisionCase.getCaseNo());
            todo.setCaseName(supervisionCase.getCaseName());
            todo.setUserId(supervisionCase.getHandlerId());
            todo.setUserName(supervisionCase.getHandlerName());
            todo.setDeptId(supervisionCase.getDeptId());
            todo.setDeptName(supervisionCase.getDeptName());
            todo.setDueDate(LocalDate.now().plusDays(Math.max(0, remainingDays)));
            todo.setPriority("URGENT".equals(priority) ? TodoItem.PRIORITY_HIGH : TodoItem.PRIORITY_NORMAL);
            todo.setStatus(TodoItem.STATUS_TODO);
            todo.setCreateTime(LocalDateTime.now());
            todo.setUpdateTime(LocalDateTime.now());

            todoItemMapper.insert(todo);
        }
    }

    /**
     * 推送提醒给用户
     */
    private void pushAlertToUser(SupervisionCase supervisionCase, String stageName, long remainingDays) {
        if (supervisionCase.getHandlerId() == null) {
            return;
        }

        // WebSocket推送
        webSocketPushService.pushExpiringAlert(
                supervisionCase.getHandlerId(),
                stageName,
                supervisionCase.getCaseNo(),
                (int) remainingDays
        );
    }

    /**
     * 发送紧急预警
     */
    private void sendUrgentAlert(SupervisionCase supervisionCase, String stageName) {
        // 推送给承办人
        if (supervisionCase.getHandlerId() != null) {
            webSocketPushService.pushWarningAlert(
                    supervisionCase.getHandlerId(),
                    supervisionCase,
                    "RED",
                    stageName + "即将超期"
            );
        }

        // 推送预警消息
        MessagePush message = new MessagePush();
        message.setTitle("【紧急】案件 " + supervisionCase.getCaseNo() + " 预警");
        message.setContent("案件 " + supervisionCase.getCaseNo() + " (" + supervisionCase.getCaseName() + ") 的" + stageName + "期限即将超期，请及时处理！");
        message.setMessageType(MessagePush.TYPE_CASE_ALERT);
        message.setPriority(MessagePush.PRIORITY_URGENT);
        message.setCaseId(supervisionCase.getCaseId());
        message.setCaseNo(supervisionCase.getCaseNo());
        message.setReceiverId(supervisionCase.getHandlerId());
        message.setReceiverName(supervisionCase.getHandlerName());
        message.setChannel(MessagePush.CHANNEL_SYSTEM);
        message.setStatus(MessagePush.STATUS_PENDING);
        message.setCreateTime(LocalDateTime.now());
        message.setUpdateTime(LocalDateTime.now());

        messagePushMapper.insert(message);
    }

    /**
     * 比较预警级别
     */
    private int compareWarning(String w1, String w2) {
        String[] levels = {SupervisionCase.WARNING_GREEN, SupervisionCase.WARNING_YELLOW,
                SupervisionCase.WARNING_ORANGE, SupervisionCase.WARNING_RED};
        return Integer.compare(
                Arrays.asList(levels).indexOf(w1),
                Arrays.asList(levels).indexOf(w2)
        );
    }
}
