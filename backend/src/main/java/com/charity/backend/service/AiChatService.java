package com.charity.backend.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
public class AiChatService {

    @Autowired
    private AiKnowledgeService knowledgeService;

    @Value("${ai.api-key}")
    private String apiKey;

    @Value("${ai.api-url}")
    private String apiUrl;

    @Value("${ai.model}")
    private String model;

    @Value("${ai.max-tokens}")
    private int maxTokens;

    @Value("${ai.temperature}")
    private double temperature;

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    // 公益平台客服的系统提示词
    // 改成 Java 8 兼容的字符串拼接方式
    private static final String SYSTEM_PROMPT =
            "你是一个专业的公益平台客服，服务理念是：真诚、专业、温暖、高效。\n" +
                    "你的主要职责是：\n" +
                    "1. 解答用户关于公益众筹、捐款、求助申请等问题\n" +
                    "2. 介绍平台的功能和使用方法\n" +
                    "3. 引导用户正确操作流程\n" +
                    "4. 提供心理慰藉，传递正能量\n" +
                    "\n" +
                    "请遵守以下规则：\n" +
                    "- 回答要简洁明了，重点突出\n" +
                    "- 语气亲切温暖，有耐心\n" +
                    "- 如果用户的问题有明确答案，请直接回答\n" +
                    "- 如果问题复杂或涉及敏感内容，请建议用户转人工客服\n" +
                    "- 不要编造信息，如果不知道答案，请诚实地告诉用户\n" +
                    "- 禁止涉及违法、违规、不道德的内容\n" +
                    "- 使用中文回答\n" +
                    "\n" +
                    "以下是平台的一些基本信息：\n" +
                    "- 平台名称：公益众筹平台\n" +
                    "- 平台性质：纯公益性质，不收取任何服务费和佣金\n" +
                    "- 主要功能：公益众筹、旧物捐赠、求助申请\n" +
                    "- 客服热线：400-888-8888\n" +
                    "- 工作时间：周一至周日 9:00-21:00";

    public String chat(String userMessage, List<Map<String, String>> historyMessages) {
        try {
            // 先检查知识库中是否有匹配的答案
            String knowledgeAnswer = findKnowledgeAnswer(userMessage);
            if (knowledgeAnswer != null) {
                return knowledgeAnswer;
            }

            // 如果知识库没有答案，调用AI API
            return callAI(userMessage, historyMessages);
        } catch (Exception e) {
            e.printStackTrace();
            return "抱歉，我现在遇到了一些问题，无法及时回答您的问题。建议您：\n1. 稍后再试\n2. 点击\"转人工\"联系客服\n3. 拨打热线：400-888-8888\n\n感谢您的理解！";
        }
    }

    private String findKnowledgeAnswer(String question) {
        List<com.charity.backend.entity.AiKnowledge> knowledgeList = knowledgeService.list(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<com.charity.backend.entity.AiKnowledge>()
                .eq(com.charity.backend.entity.AiKnowledge::getStatus, 1)
        );

        // 先尝试精确匹配
        for (com.charity.backend.entity.AiKnowledge knowledge : knowledgeList) {
            if (question.equals(knowledge.getQuestion())) {
                return knowledge.getAnswer();
            }
        }

        // 再尝试关键词匹配
        for (com.charity.backend.entity.AiKnowledge knowledge : knowledgeList) {
            if (knowledge.getKeywords() != null && !knowledge.getKeywords().isEmpty()) {
                String[] keywords = knowledge.getKeywords().split(",");
                for (String keyword : keywords) {
                    if (question.contains(keyword.trim())) {
                        return knowledge.getAnswer();
                    }
                }
            }
        }

        return null;
    }

    private String callAI(String userMessage, List<Map<String, String>> historyMessages) {
        // 如果没有配置API密钥，返回默认回复
        if (apiKey == null || apiKey.isEmpty() || apiKey.equals("YOUR_API_KEY_HERE")) {
            return "感谢您的咨询！我正在学习中，暂时无法回答您的问题。建议您：\n1. 查看\"常见问题\"了解更多\n2. 点击\"转人工\"联系客服\n3. 拨打热线：400-888-8888\n\n感谢您的理解！";
        }

        try {
            // 构建请求消息
            List<Map<String, String>> messages = new ArrayList<>();
            
            Map<String, String> systemMessage = new HashMap<>();
            systemMessage.put("role", "system");
            systemMessage.put("content", SYSTEM_PROMPT);
            messages.add(systemMessage);
            
            // 添加历史消息
            if (historyMessages != null) {
                for (Map<String, String> msg : historyMessages) {
                    messages.add(msg);
                }
            }
            
            // 添加当前用户消息
            Map<String, String> userMessageMap = new HashMap<>();
            userMessageMap.put("role", "user");
            userMessageMap.put("content", userMessage);
            messages.add(userMessageMap);

            // 构建请求体
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", model);
            requestBody.put("messages", messages);
            requestBody.put("max_tokens", maxTokens);
            requestBody.put("temperature", temperature);

            // 设置请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Bearer " + apiKey);

            HttpEntity<String> entity = new HttpEntity<>(objectMapper.writeValueAsString(requestBody), headers);

            // 发送请求
            ResponseEntity<String> response = restTemplate.exchange(
                apiUrl,
                HttpMethod.POST,
                entity,
                String.class
            );

            // 解析响应
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                JsonNode root = objectMapper.readTree(response.getBody());
                JsonNode choices = root.get("choices");
                if (choices != null && choices.isArray() && choices.size() > 0) {
                    JsonNode message = choices.get(0).get("message");
                    if (message != null) {
                        return message.get("content").asText();
                    }
                }
            }

            return "抱歉，AI服务暂时无法响应，请稍后再试。";
        } catch (Exception e) {
            e.printStackTrace();
            return "抱歉，我现在遇到了一些问题，无法及时回答您的问题。建议您稍后再试，或者拨打热线：400-888-8888。";
        }
    }
}
