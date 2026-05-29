package com.legal.government.task;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.legal.government.entity.*;
import com.legal.government.mapper.*;
import com.legal.government.service.CrossDeptMessageService;
import com.legal.government.websocket.WebSocketPushService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.*;

/**
 * 跨部门消息同步定时任务
 * 从公安、法院系统同步消息，推送给相关人员
 */
@Component
public class CrossDeptMessageSyncTask {

    private static final Logger log = LoggerFactory.getLogger(CrossDeptMessageSyncTask.class);

    @Autowired
    private CrossDeptMessageService crossDeptMessageService;

    @Autowired
    private CrossDeptMessageMapper crossDeptMessageMapper;

    @Autowired
    private CrossDeptMessageReceiverMapper receiverMapper;

    @Autowired
    private WebSocketPushService webSocketPushService;

    @Autowired
    private MessagePushMapper messagePushMapper;

    @Autowired
    private TodoItemMapper todoItemMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private CaseInfoMapper caseInfoMapper;

    // 外部系统API配置（从配置文件读取）
    @Value("${external.api.police.url:}")
    private String policeApiUrl;

    @Value("${external.api.court.url:}")
    private String courtApiUrl;

    @Value("${external.api.police.enabled:false}")
    private boolean policeApiEnabled;

    @Value("${external.api.court.enabled:false}")
    private boolean courtApiEnabled;

    /**
     * 每5分钟执行 - 同步公安消息
     */
    @Scheduled(cron = "0 0/5 * * * ?")
    @Transactional
    public void syncPoliceMessages() {
        if (!policeApiEnabled || policeApiUrl == null || policeApiUrl.isEmpty()) {
            log.debug("公安API未启用或未配置，跳过同步");
            return;
        }

        log.info("开始同步公安消息...");

        try {
            // 从公安系统获取新消息
            List<CrossDeptMessage> newMessages = fetchMessagesFromPoliceApi();

            for (CrossDeptMessage message : newMessages) {
                // 检查是否已存在（通过消息编号）
                if (!isMessageExists(message.getMessageNo())) {
                    // 接收并处理消息
                    CrossDeptMessage savedMessage = crossDeptMessageService.receiveMessage(message);

                    // 推送消息给相关人员
                    pushMessageToReceivers(savedMessage);

                    // 自动创建待办
                    autoCreateTodoForMessage(savedMessage);

                    log.info("成功同步公安消息: {}", savedMessage.getMessageTitle());
                }
            }

            log.info("公安消息同步完成，共处理 {} 条消息", newMessages.size());

        } catch (Exception e) {
            log.error("同步公安消息失败: {}", e.getMessage(), e);
        }
    }

    /**
     * 每5分钟执行 - 同步法院消息
     */
    @Scheduled(cron = "0 2/5 * * * ?")  // 延迟2秒，避免与公安同步同时执行
    @Transactional
    public void syncCourtMessages() {
        if (!courtApiEnabled || courtApiUrl == null || courtApiUrl.isEmpty()) {
            log.debug("法院API未启用或未配置，跳过同步");
            return;
        }

        log.info("开始同步法院消息...");

        try {
            // 从法院系统获取新消息
            List<CrossDeptMessage> newMessages = fetchMessagesFromCourtApi();

            for (CrossDeptMessage message : newMessages) {
                // 检查是否已存在
                if (!isMessageExists(message.getMessageNo())) {
                    CrossDeptMessage savedMessage = crossDeptMessageService.receiveMessage(message);

                    // 推送消息给相关人员
                    pushMessageToReceivers(savedMessage);

                    // 自动创建待办
                    autoCreateTodoForMessage(savedMessage);

                    log.info("成功同步法院消息: {}", savedMessage.getMessageTitle());
                }
            }

            log.info("法院消息同步完成，共处理 {} 条消息", newMessages.size());

        } catch (Exception e) {
            log.error("同步法院消息失败: {}", e.getMessage(), e);
        }
    }

    /**
     * 每小时执行 - 检查未处理消息，发送提醒
     */
    @Scheduled(cron = "0 30 * * * ?")
    @Transactional
    public void checkUnprocessedMessages() {
        log.info("开始检查未处理消息...");

        LocalDateTime oneDayAgo = LocalDateTime.now().minusDays(1);

        // 查询24小时内收到的未确认消息
        List<CrossDeptMessage> unconfirmedMessages = crossDeptMessageMapper.selectList(
                new LambdaQueryWrapper<CrossDeptMessage>()
                        .eq(CrossDeptMessage::getStatus, CrossDeptMessage.STATUS_RECEIVED)
                        .ge(CrossDeptMessage::getReceiveTime, oneDayAgo)
        );

        for (CrossDeptMessage message : unconfirmedMessages) {
            // 发送催办提醒
            sendReminderToReceivers(message);
        }

        log.info("未处理消息检查完成，共 {} 条未确认消息", unconfirmedMessages.size());
    }

    /**
     * 每天早上8点执行 - 发送跨部门消息日报
     */
    @Scheduled(cron = "0 0 8 * * ?")
    @Transactional
    public void sendDailyMessageReport() {
        log.info("开始生成跨部门消息日报...");

        LocalDateTime todayStart = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);
        LocalDateTime todayEnd = LocalDateTime.now().withHour(23).withMinute(59).withSecond(59);

        // 统计今日接收的公安消息
        long policeMessages = crossDeptMessageMapper.selectCount(
                new LambdaQueryWrapper<CrossDeptMessage>()
                        .eq(CrossDeptMessage::getSourceOrgType, CrossDeptMessage.SOURCE_ORG_POLICE)
                        .between(CrossDeptMessage::getReceiveTime, todayStart, todayEnd)
        );

        // 统计今日接收的法院消息
        long courtMessages = crossDeptMessageMapper.selectCount(
                new LambdaQueryWrapper<CrossDeptMessage>()
                        .eq(CrossDeptMessage::getSourceOrgType, CrossDeptMessage.SOURCE_ORG_COURT)
                        .between(CrossDeptMessage::getReceiveTime, todayStart, todayEnd)
        );

        // 统计待处理消息
        long pendingMessages = crossDeptMessageMapper.selectCount(
                new LambdaQueryWrapper<CrossDeptMessage>()
                        .in(CrossDeptMessage::getStatus,
                                CrossDeptMessage.STATUS_PENDING,
                                CrossDeptMessage.STATUS_RECEIVED)
        );

        // 推送给案件管理部门
        List<User> caseManagers = userMapper.selectList(
                new LambdaQueryWrapper<User>()
                        .eq(User::getRole, "CASE_MANAGER")
                        .eq(User::getStatus, User.STATUS_ACTIVE)
        );

        for (User manager : caseManagers) {
            webSocketPushService.pushSystemNotification(
                    manager.getId(),
                    "跨部门消息日报",
                    String.format("今日接收：公安消息 %d 条，法院消息 %d 条；待处理消息共 %d 条",
                            policeMessages, courtMessages, pendingMessages)
            );
        }

        log.info("跨部门消息日报生成完成，公安:{}，法院:{}，待处理:{}",
                policeMessages, courtMessages, pendingMessages);
    }

    /**
     * 从公安API获取消息
     */
    private List<CrossDeptMessage> fetchMessagesFromPoliceApi() {
        List<CrossDeptMessage> messages = new ArrayList<>();

        try {
            RestTemplate restTemplate = new RestTemplate();
            HttpHeaders headers = new HttpHeaders();
            headers.set("Content-Type", "application/json");
            // 添加认证头
            // headers.set("Authorization", "Bearer " + token);

            String url = policeApiUrl + "/api/notifications";
            HttpEntity<String> entity = new HttpEntity<>(headers);

            ResponseEntity<Map> response = restTemplate.exchange(url, HttpMethod.GET, entity, Map.class);

            if (response.getBody() != null && response.getBody().containsKey("messages")) {
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> rawMessages = (List<Map<String, Object>>) response.getBody().get("messages");

                for (Map<String, Object> raw : rawMessages) {
                    CrossDeptMessage message = parsePoliceMessage(raw);
                    if (message != null) {
                        messages.add(message);
                    }
                }
            }

        } catch (Exception e) {
            log.warn("调用公安API失败: {}", e.getMessage());
        }

        return messages;
    }

    /**
     * 从法院API获取消息
     */
    private List<CrossDeptMessage> fetchMessagesFromCourtApi() {
        List<CrossDeptMessage> messages = new ArrayList<>();

        try {
            RestTemplate restTemplate = new RestTemplate();
            HttpHeaders headers = new HttpHeaders();
            headers.set("Content-Type", "application/json");

            String url = courtApiUrl + "/api/notifications";
            HttpEntity<String> entity = new HttpEntity<>(headers);

            ResponseEntity<Map> response = restTemplate.exchange(url, HttpMethod.GET, entity, Map.class);

            if (response.getBody() != null && response.getBody().containsKey("messages")) {
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> rawMessages = (List<Map<String, Object>>) response.getBody().get("messages");

                for (Map<String, Object> raw : rawMessages) {
                    CrossDeptMessage message = parseCourtMessage(raw);
                    if (message != null) {
                        messages.add(message);
                    }
                }
            }

        } catch (Exception e) {
            log.warn("调用法院API失败: {}", e.getMessage());
        }

        return messages;
    }

    /**
     * 解析公安消息
     */
    private CrossDeptMessage parsePoliceMessage(Map<String, Object> raw) {
        try {
            CrossDeptMessage message = new CrossDeptMessage();
            message.setMessageNo((String) raw.get("messageNo"));
            message.setSourceOrgType(CrossDeptMessage.SOURCE_ORG_POLICE);
            message.setSourceOrgCode((String) raw.get("orgCode"));
            message.setSourceOrgName((String) raw.get("orgName"));
            message.setMessageType((String) raw.get("messageType"));
            message.setMessageTitle((String) raw.get("title"));
            message.setMessageContent((String) raw.get("content"));
            message.setCaseNo((String) raw.get("caseNo"));
            message.setPriority(calculatePriority((String) raw.get("messageType")));

            // 尝试关联本院案件
            String caseNo = (String) raw.get("caseNo");
            if (caseNo != null) {
                CaseInfo caseInfo = caseInfoMapper.selectByCaseNo(caseNo);
                if (caseInfo != null) {
                    message.setCaseId(caseInfo.getId());
                    message.setCaseName(caseInfo.getCaseName());
                }
            }

            return message;

        } catch (Exception e) {
            log.error("解析公安消息失败: {}", e.getMessage());
            return null;
        }
    }

    /**
     * 解析法院消息
     */
    private CrossDeptMessage parseCourtMessage(Map<String, Object> raw) {
        try {
            CrossDeptMessage message = new CrossDeptMessage();
            message.setMessageNo((String) raw.get("messageNo"));
            message.setSourceOrgType(CrossDeptMessage.SOURCE_ORG_COURT);
            message.setSourceOrgCode((String) raw.get("orgCode"));
            message.setSourceOrgName((String) raw.get("orgName"));
            message.setMessageType((String) raw.get("messageType"));
            message.setMessageTitle((String) raw.get("title"));
            message.setMessageContent((String) raw.get("content"));
            message.setCaseNo((String) raw.get("caseNo"));
            message.setPriority(calculatePriority((String) raw.get("messageType")));

            // 尝试关联本院案件
            String caseNo = (String) raw.get("caseNo");
            if (caseNo != null) {
                CaseInfo caseInfo = caseInfoMapper.selectByCaseNo(caseNo);
                if (caseInfo != null) {
                    message.setCaseId(caseInfo.getId());
                    message.setCaseName(caseInfo.getCaseName());
                }
            }

            return message;

        } catch (Exception e) {
            log.error("解析法院消息失败: {}", e.getMessage());
            return null;
        }
    }

    /**
     * 根据消息类型计算优先级
     */
    private String calculatePriority(String messageType) {
        if (messageType == null) {
            return CrossDeptMessage.PRIORITY_NORMAL;
        }

        return switch (messageType) {
            case "CASE_WITHDRAWN", "CASE_RETURNED", "TRIAL_POSTPONED" -> CrossDeptMessage.PRIORITY_URGENT;
            case "INVESTIGATION_TERMINATED", "CASE_RESUBMITTED", "TRIAL_DATE_CHANGED" -> CrossDeptMessage.PRIORITY_HIGH;
            default -> CrossDeptMessage.PRIORITY_NORMAL;
        };
    }

    /**
     * 检查消息是否已存在
     */
    private boolean isMessageExists(String messageNo) {
        if (messageNo == null) {
            return false;
        }
        return crossDeptMessageMapper.selectCount(
                new LambdaQueryWrapper<CrossDeptMessage>()
                        .eq(CrossDeptMessage::getMessageNo, messageNo)
        ) > 0;
    }

    /**
     * 推送消息给接收人
     */
    private void pushMessageToReceivers(CrossDeptMessage message) {
        List<CrossDeptMessageReceiver> receivers = receiverMapper.selectByMessageId(message.getId());

        for (CrossDeptMessageReceiver receiver : receivers) {
            // WebSocket推送
            webSocketPushService.pushCrossDeptMessage(receiver.getReceiverUserId(), message);

            // 同时创建站内消息
            createPushMessage(message, receiver.getReceiverUserId(), receiver.getReceiverUserName());
        }

        // 如果没有指定接收人，默认推送给案件承办人和案管部门
        if (receivers.isEmpty() && message.getCaseId() != null) {
            // 查询案件承办人
            CaseInfo caseInfo = caseInfoMapper.selectById(message.getCaseId());
            if (caseInfo != null && caseInfo.getHandlerId() != null) {
                webSocketPushService.pushCrossDeptMessage(caseInfo.getHandlerId(), message);
                createPushMessage(message, caseInfo.getHandlerId(), caseInfo.getHandlerName());
            }
        }
    }

    /**
     * 创建推送消息
     */
    private void createPushMessage(CrossDeptMessage message, Long userId, String userName) {
        MessagePush pushMessage = new MessagePush();
        pushMessage.setTitle("【跨部门】" + message.getMessageTitle());
        pushMessage.setContent(message.getMessageContent());
        pushMessage.setMessageType(MessagePush.TYPE_SYSTEM_NOTICE);
        pushMessage.setPriority(message.getPriority());
        pushMessage.setCaseId(message.getCaseId());
        pushMessage.setCaseNo(message.getCaseNo());
        pushMessage.setReceiverId(userId);
        pushMessage.setReceiverName(userName);
        pushMessage.setChannel(MessagePush.CHANNEL_SYSTEM);
        pushMessage.setStatus(MessagePush.STATUS_PENDING);
        pushMessage.setCreateTime(LocalDateTime.now());
        pushMessage.setUpdateTime(LocalDateTime.now());

        messagePushMapper.insert(pushMessage);
    }

    /**
     * 为消息自动创建待办
     */
    private void autoCreateTodoForMessage(CrossDeptMessage message) {
        // 需要回复的消息才创建待办
        if (!needsReply(message.getMessageType())) {
            return;
        }

        // 检查是否已创建过相关待办
        LambdaQueryWrapper<TodoItem> wrapper = new LambdaQueryWrapper<TodoItem>()
                .eq(TodoItem::getCaseId, message.getCaseId())
                .like(TodoItem::getTitle, message.getMessageType());

        if (todoItemMapper.selectCount(wrapper) > 0) {
            return;
        }

        TodoItem todo = new TodoItem();
        todo.setTitle("【待回复】" + message.getMessageTitle());
        todo.setContent("收到来自" + message.getSourceOrgName() + "的消息：\n" + message.getMessageContent());
        todo.setTodoType("CROSS_DEPT_REPLY");
        todo.setCaseId(message.getCaseId());
        todo.setCaseNo(message.getCaseNo());
        todo.setCaseName(message.getCaseName());
        todo.setPriority(MessagePush.PRIORITY_URGENT.equals(message.getPriority()) ?
                TodoItem.PRIORITY_HIGH : TodoItem.PRIORITY_NORMAL);

        // 设置承办人为待办负责人
        if (message.getCaseId() != null) {
            CaseInfo caseInfo = caseInfoMapper.selectById(message.getCaseId());
            if (caseInfo != null) {
                todo.setUserId(caseInfo.getHandlerId());
                todo.setUserName(caseInfo.getHandlerName());
                todo.setDeptId(caseInfo.getDepartmentId());
                todo.setDeptName(caseInfo.getDepartmentName());
            }
        }

        // 设置回复期限（48小时）
        todo.setDueDate(java.time.LocalDate.now().plusDays(2));
        todo.setStatus(TodoItem.STATUS_TODO);
        todo.setCreateTime(LocalDateTime.now());
        todo.setUpdateTime(LocalDateTime.now());

        todoItemMapper.insert(todo);

        log.info("为跨部门消息创建待办: {}", message.getMessageTitle());
    }

    /**
     * 判断消息是否需要回复
     */
    private boolean needsReply(String messageType) {
        if (messageType == null) {
            return false;
        }

        Set<String> needReplyTypes = Set.of(
                "CASE_WITHDRAWN",
                "INVESTIGATION_TERMINATED",
                "CASE_RESUBMITTED",
                "CASE_RETURNED",
                "TRIAL_POSTPONED"
        );

        return needReplyTypes.contains(messageType);
    }

    /**
     * 发送催办提醒
     */
    private void sendReminderToReceivers(CrossDeptMessage message) {
        List<CrossDeptMessageReceiver> receivers = receiverMapper.selectByMessageId(message.getId());

        for (CrossDeptMessageReceiver receiver : receivers) {
            webSocketPushService.pushSystemNotification(
                    receiver.getReceiverUserId(),
                    "消息催办提醒",
                    "您有一条来自" + message.getSourceOrgName() + "的消息尚未处理：" + message.getMessageTitle()
            );
        }
    }
}
