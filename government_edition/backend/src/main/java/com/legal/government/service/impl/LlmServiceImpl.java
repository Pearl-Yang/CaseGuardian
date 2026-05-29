package com.legal.government.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.legal.government.entity.AiExtractionLog;
import com.legal.government.mapper.AiExtractionLogMapper;
import com.legal.government.service.LlmService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.HttpClientErrorException;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * LLM服务实现 - 支持OpenAI API
 *
 * 配置方式：
 * 1. application.yml 中配置 llm.api_key 和 llm.endpoint
 * 2. 支持更换为文心一言等其他模型
 */
@Slf4j
@Service
public class LlmServiceImpl implements LlmService {

    protected final Logger log = LoggerFactory.getLogger(getClass());

    // ==================== 配置参数 ====================

    @Value("${llm.api.key:}")
    private String apiKey;

    @Value("${llm.api.endpoint:https://api.openai.com/v1}")
    private String endpoint;

    @Value("${llm.model.default:gpt-4}")
    private String defaultModel;

    @Value("${llm.model.alternative:}")
    private String alternativeModel; // 备用模型（如gpt-3.5-turbo）

    @Value("${llm.timeout.ms:30000}")
    private int timeoutMs;

    @Value("${llm.max.retries:3}")
    private int maxRetries;

    @Value("${llm.enabled:true}")
    private boolean llmEnabled;

    // ==================== 依赖 ====================

    @Autowired(required = false)
    private AiExtractionLogMapper extractionLogMapper; // 可选依赖

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    // ==================== 常量定义 ====================

    // 支持的模型列表
    public static final String MODEL_GPT4 = "gpt-4";
    public static final String MODEL_GPT35 = "gpt-3.5-turbo";
    public static final String MODEL_QIANFAN = "ernie-bot"; // 文心一言
    public static final String MODEL_CHATGLM = "chatglm";

    // 法律文书Prompt模板（从数据库加载或配置文件）
    private static final String DEFAULT_PROSECUTION_PROMPT = """
        你是一位专业的检察业务助手。请从以下刑事起诉书中精确提取案卡信息。

        文书内容：
        %s

        请提取以下字段（JSON格式）：
        {
          "case_name": "案件名称",
          "case_cause": "案由",
          "suspects": [{"name": "", "gender": "", "birth_date": "", "id_card": ""}],
          "charge": "指控罪名",
          "criminal_time": "犯罪时间",
          "criminal_location": "犯罪地点",
          "arrest_date": "抓获日期",
          "measure_type": "强制措施类型",
          "evidence_summary": "证据摘要"
        }

        要求：
        1. 严格基于文本提取，不推测
        2. 日期格式：YYYY-MM-DD
        3. 多个嫌疑人用JSON数组
        4. 无法提取的字段返回null
        5. 只返回JSON，不包含其他文本
        """;

    // ==================== 构造函数 ====================

    public LlmServiceImpl() {
        this.restTemplate = new RestTemplate();
        this.objectMapper = new ObjectMapper();
    }

    // ==================== 核心方法 ====================

    @Override
    public Map<String, Object> extract(String text, String prompt, List<String> fields) {
        String fullPrompt = buildPrompt(text, prompt, fields);
        return callLlm(fullPrompt);
    }

    @Override
    public Map<String, Object> extract(String text, String prompt, Map<String, Object> context) {
        String fullPrompt = buildPromptWithContext(text, prompt, context);
        return callLlm(fullPrompt);
    }

    /**
     * 调用LLM API（核心方法）
     */
    private Map<String, Object> callLlm(String prompt) {
        if (!llmEnabled) {
            log.warn("LLM服务已禁用，使用空结果");
            return new HashMap<>();
        }

        if (StringUtils.isBlank(apiKey)) {
            log.warn("LLM API密钥未配置");
            return fallbackToRuleBased(prompt);
        }

        int retryCount = 0;
        while (retryCount < maxRetries) {
            try {
                // 1. 构建请求
                Map<String, Object> requestBody = buildRequest(prompt, defaultModel);

                // 2. 设置HTTP头
                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                headers.setBearerAuth(apiKey);

                HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

                // 3. 发送请求
                long startTime = System.currentTimeMillis();
                String url = endpoint + "/chat/completions";

                ResponseEntity<Map> response;
                try {
                    response = restTemplate.exchange(
                            url,
                            HttpMethod.POST,
                            entity,
                            Map.class
                    );
                } catch (HttpClientErrorException e) {
                    if (e.getStatusCode() == HttpStatus.UNAUTHORIZED) {
                        log.error("LLM API密钥无效，请检查配置");
                        return fallbackToRuleBased(prompt);
                    } else if (e.getStatusCode() == HttpStatus.TOO_MANY_REQUESTS) {
                        log.warn("LLM API调用超限，等待重试");
                        sleep(2000);
                        retryCount++;
                        continue;
                    } else {
                        throw e;
                    }
                }

                long duration = System.currentTimeMillis() - startTime;

                // 4. 解析响应
                Map<String, Object> result = parseResponse(response.getBody());

                // 5. 记录日志
                logLlmCall(prompt, result, defaultModel, duration);

                return result;

            } catch (Exception e) {
                log.error("LLM调用失败（第{}次重试）: {}", retryCount + 1, e.getMessage(), e);
                retryCount++;

                if (retryCount >= maxRetries) {
                    log.error("LLM调用失败，已达最大重试次数，降级到规则引擎");
                    return fallbackToRuleBased(prompt);
                }

                // 指数退避
                sleep((long) Math.pow(2, retryCount) * 1000);
            }
        }

        return new HashMap<>();
    }

    /**
     * 构建OpenAI请求体
     */
    private Map<String, Object> buildRequest(String prompt, String model) {
        Map<String, Object> request = new HashMap<>();

        // 模型
        request.put("model", model);

        // 消息
        List<Map<String, String>> messages = new ArrayList<>();
        Map<String, String> systemMsg = new HashMap<>();
        systemMsg.put("role", "system");
        systemMsg.put("content", "你是一位专业的检察业务助手，擅长从法律文书中提取信息。只返回JSON格式数据，不包含其他说明。");
        messages.add(systemMsg);

        Map<String, String> userMsg = new HashMap<>();
        userMsg.put("role", "user");
        userMsg.put("content", prompt);
        messages.add(userMsg);

        request.put("messages", messages);

        // 参数
        request.put("temperature", 0.1); // 低温度保证稳定性
        request.put("top_p", 1.0);
        request.put("max_tokens", 2000); // 限制输出长度

        return request;
    }

    /**
     * 解析OpenAI响应
     */
    private Map<String, Object> parseResponse(Map<String, Object> responseBody) {
        Map<String, Object> result = new HashMap<>();

        try {
            if (responseBody == null) {
                return result;
            }

            // 获取choices
            List<Map<String, Object>> choices = (List<Map<String, Object>>) responseBody.get("choices");
            if (choices == null || choices.isEmpty()) {
                return result;
            }

            // 获取第一条消息内容
            Map<String, Object> firstChoice = choices.get(0);
            Map<String, Object> message = (Map<String, Object>) firstChoice.get("message");
            String content = (String) message.get("content");

            // 提取JSON部分
            String jsonStr = extractJsonFromText(content);
            if (jsonStr != null) {
                Map<String, Object> extracted = objectMapper.readValue(jsonStr, Map.class);
                result.putAll(extracted);
            }

        } catch (Exception e) {
            log.error("解析LLM响应失败", e);
        }

        return result;
    }

    /**
     * 从文本中提取JSON
     */
    private String extractJsonFromText(String text) {
        if (text == null) return null;

        // 查找第一个{和最后一个}
        int start = text.indexOf('{');
        int end = text.lastIndexOf('}');

        if (start >= 0 && end > start) {
            return text.substring(start, end + 1);
        }

        return null;
    }

    /**
     * 构建Prompt
     */
    private String buildPrompt(String text, String template, List<String> fields) {
        StringBuilder sb = new StringBuilder();

        // 截断文本（避免超出token限制）
        String truncatedText = text.length() > 4000 ? text.substring(0, 4000) + "..." : text;

        sb.append(String.format(template, truncatedText));
        sb.append("\n\n需要提取的字段：");
        if (fields != null) {
            for (String field : fields) {
                sb.append("\n- ").append(field);
            }
        }

        return sb.toString();
    }

    /**
     * 构建带上下文的Prompt
     */
    private String buildPromptWithContext(String text, String template, Map<String, Object> context) {
        StringBuilder sb = new StringBuilder();
        sb.append("上下文信息：\n");

        if (context != null) {
            for (Map.Entry<String, Object> entry : context.entrySet()) {
                sb.append(entry.getKey()).append(": ").append(entry.getValue()).append("\n");
            }
        }

        sb.append("\n文书内容：\n");
        sb.append(text.length() > 4000 ? text.substring(0, 4000) + "..." : text);
        sb.append("\n\n");
        sb.append(template);

        return sb.toString();
    }

    /**
     * 降级到规则提取（LLM不可用时）
     */
    private Map<String, Object> fallbackToRuleBased(String prompt) {
        log.info("使用规则引擎作为降级方案");
        Map<String, Object> result = new HashMap<>();
        // 这里可以调用NlpExtractionService
        return result;
    }

    /**
     * 记录LLM调用日志
     */
    private void logLlmCall(String prompt, Map<String, Object> result, String model, long durationMs) {
        AiExtractionLog log = new AiExtractionLog();
        log.setTaskId(UUID.randomUUID().toString());
        log.setLlmModel(model);
        log.setLlmProvider("openai");
        log.setTotalTokens(estimateTokenCount(prompt) + estimateTokenCount(result.toString()));
        log.setExtractionMode("llm");
        log.setExtractionDetails(prompt.substring(0, Math.min(prompt.length(), 500)));
        log.setTotalDurationMs((int) durationMs);

        // TODO: 保存到数据库（需要注入Repository）
        // aiExtractionLogRepository.insert(log);
    }

    /**
     * 估算Token数量（简化版）
     */
    private int estimateTokenCount(String text) {
        // 粗略估算：1个token约等于4个字符（英文）或1.5个汉字
        if (text == null) return 0;
        int chineseCount = 0;
        int englishCount = 0;
        for (char c : text.toCharArray()) {
            if (c >= 0x4E00 && c <= 0x9FFF) {
                chineseCount++;
            } else if (c <= 127) {
                englishCount++;
            }
        }
        return chineseCount + englishCount / 4;
    }

    /**
     * 休眠
     */
    private void sleep(long ms) {
        try {
            TimeUnit.MILLISECONDS.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    // ==================== 其他接口实现 ====================

    @Override
    public String classifyDocumentType(String text) {
        String prompt = """
            请判断以下法律文书的类型，只返回类型名称（如：起诉书、判决书、起诉意见书、不起诉决定书、裁定书）。

            文书内容：
            %s
            """.formatted(text.length() > 1000 ? text.substring(0, 1000) : text);

        Map<String, Object> result = extract(text, prompt, List.of());
        if (result.containsKey("type")) {
            return result.get("type").toString();
        }
        return "其他";
    }

    @Override
    public List<String> extractEntities(String text, String entityType) {
        String prompt = """
            从以下法律文书中提取%s实体，返回JSON数组。

            文书内容：
            %s

            只返回数组，如：["张三", "李四"]
            """.formatted(entityType, text.length() > 2000 ? text.substring(0, 2000) : text);

        Map<String, Object> result = extract(text, prompt, List.of());
        if (result.containsKey("entities")) {
            Object entities = result.get("entities");
            if (entities instanceof List) {
                return (List<String>) entities;
            }
        }
        return new ArrayList<>();
    }

    @Override
    public List<String> detectLogicalErrors(String text) {
        String prompt = """
            请分析以下法律文书是否存在逻辑矛盾或错误，返回JSON数组。
            检查项：日期矛盾、当事人信息不一致、事实与证据不符、法律引用错误。

            文书内容：
            %s

            返回格式：
            {
              "errors": [
                {"type": "日期矛盾", "description": "...", "severity": "high/medium/low"}
              ]
            }
            """.formatted(text.length() > 2000 ? text.substring(0, 2000) : text);

        Map<String, Object> result = extract(text, prompt, List.of());
        if (result.containsKey("errors")) {
            Object errors = result.get("errors");
            if (errors instanceof List) {
                List<Map<String, Object>> errorList = (List<Map<String, Object>>) errors;
                return errorList.stream()
                        .map(e -> e.get("description").toString())
                        .toList();
            }
        }
        return new ArrayList<>();
    }

    @Override
    public List<Map<String, Object>> recommendSimilarCases(String caseDescription, int limit) {
        // TODO: 基于知识图谱或向量相似度推荐
        log.warn("相似案例推荐功能待实现");
        return new ArrayList<>();
    }

    @Override
    public String getCurrentModel() {
        return defaultModel;
    }

    @Override
    public void switchModel(String model) {
        if (Arrays.asList(MODEL_GPT4, MODEL_GPT35, MODEL_QIANFAN, MODEL_CHATGLM).contains(model)) {
            this.defaultModel = model;
            log.info("LLM模型已切换至：{}", model);
        } else {
            throw new IllegalArgumentException("不支持的模型：" + model);
        }
    }

    @Override
    public Map<String, Object> getApiKeyStatus() {
        Map<String, Object> status = new HashMap<>();
        status.put("enabled", llmEnabled);
        status.put("configured", StringUtils.isNotBlank(apiKey));
        status.put("endpoint", endpoint);
        status.put("model", defaultModel);
        status.put("timeoutMs", timeoutMs);
        return status;
    }
}
