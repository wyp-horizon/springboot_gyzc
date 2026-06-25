package com.charity.backend.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.charity.backend.common.Result;
import com.charity.backend.entity.*;
import com.charity.backend.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/ai")
public class AiController {

    @Autowired
    private AiKnowledgeService knowledgeService;

    @Autowired
    private AiKnowledgeCategoryService categoryService;

    @Autowired
    private AiSessionService sessionService;

    @Autowired
    private AiMessageService messageService;

    @Autowired
    private AiFeedbackService feedbackService;

    @Autowired
    private AiChatService aiChatService;

    @GetMapping("/knowledge/list")
    public Result<Page<AiKnowledge>> getKnowledgeList(@RequestParam(defaultValue = "1") Integer page,
                                                         @RequestParam(defaultValue = "10") Integer pageSize,
                                                         @RequestParam(required = false) Long categoryId) {
        Page<AiKnowledge> pageParam = new Page<>(page, pageSize);
        LambdaQueryWrapper<AiKnowledge> wrapper = new LambdaQueryWrapper<>();
        if (categoryId != null) {
            wrapper.eq(AiKnowledge::getCategoryId, categoryId);
        }
        wrapper.orderByAsc(AiKnowledge::getSort);
        Page<AiKnowledge> result = knowledgeService.page(pageParam, wrapper);
        return Result.success(result);
    }

    @GetMapping("/knowledge/enabled")
    public Result<List<AiKnowledge>> getEnabledKnowledge() {
        LambdaQueryWrapper<AiKnowledge> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AiKnowledge::getStatus, 1);
        wrapper.orderByAsc(AiKnowledge::getSort);
        List<AiKnowledge> result = knowledgeService.list(wrapper);
        return Result.success(result);
    }

    @GetMapping("/knowledge/{id}")
    public Result<AiKnowledge> getKnowledgeById(@PathVariable Long id) {
        AiKnowledge knowledge = knowledgeService.getById(id);
        return Result.success(knowledge);
    }

    @PostMapping("/knowledge")
    public Result<Void> createKnowledge(@RequestBody AiKnowledge knowledge) {
        knowledgeService.save(knowledge);
        return Result.success();
    }

    @PutMapping("/knowledge")
    public Result<Void> updateKnowledge(@RequestBody AiKnowledge knowledge) {
        knowledgeService.updateById(knowledge);
        return Result.success();
    }

    @DeleteMapping("/knowledge/{id}")
    public Result<Void> deleteKnowledge(@PathVariable Long id) {
        knowledgeService.removeById(id);
        return Result.success();
    }

    @GetMapping("/knowledge-category/list")
    public Result<List<AiKnowledgeCategory>> getCategoryList() {
        LambdaQueryWrapper<AiKnowledgeCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(AiKnowledgeCategory::getSort);
        List<AiKnowledgeCategory> list = categoryService.list(wrapper);
        return Result.success(list);
    }

    @GetMapping("/chat/list")
    public Result<Page<AiSession>> getChatList(@RequestParam(defaultValue = "1") Integer page,
                                                 @RequestParam(defaultValue = "10") Integer pageSize,
                                                 @RequestParam(required = false) Integer isManual) {
        Page<AiSession> pageParam = new Page<>(page, pageSize);
        LambdaQueryWrapper<AiSession> wrapper = new LambdaQueryWrapper<>();
        if (isManual != null) {
            wrapper.eq(AiSession::getIsManual, isManual);
        }
        wrapper.orderByDesc(AiSession::getCreateTime);
        Page<AiSession> result = sessionService.page(pageParam, wrapper);
        return Result.success(result);
    }

    @GetMapping("/chat/{sessionId}/messages")
    public Result<List<AiMessage>> getMessages(@PathVariable Long sessionId) {
        LambdaQueryWrapper<AiMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AiMessage::getSessionId, sessionId);
        wrapper.orderByAsc(AiMessage::getCreateTime);
        List<AiMessage> list = messageService.list(wrapper);
        return Result.success(list);
    }

    @PostMapping("/chat/transfer")
    public Result<Void> transferToHuman(@RequestBody Map<String, Object> params) {
        Long sessionId = Long.valueOf(params.get("sessionId").toString());
        AiSession session = sessionService.getById(sessionId);
        if (session != null) {
            session.setIsManual(1);
            sessionService.updateById(session);
        }
        return Result.success();
    }

    @GetMapping("/stats")
    public Result<Map<String, Object>> getStats() {
        Map<String, Object> stats = new HashMap<>();
        
        long sessionCount = sessionService.count();
        long knowledgeCount = knowledgeService.count();
        long feedbackCount = feedbackService.count();
        
        LambdaQueryWrapper<AiSession> manualWrapper = new LambdaQueryWrapper<>();
        manualWrapper.eq(AiSession::getIsManual, 1);
        long manualSessionCount = sessionService.count(manualWrapper);
        
        stats.put("totalSessions", sessionCount);
        stats.put("totalKnowledge", knowledgeCount);
        stats.put("totalFeedback", feedbackCount);
        stats.put("manualSessions", manualSessionCount);
        
        return Result.success(stats);
    }

    @PostMapping("/chat/send")
    @Transactional
    public Result<Map<String, Object>> sendMessage(@RequestBody Map<String, Object> params) {
        try {
            String message = (String) params.get("message");
            Long sessionId = params.get("sessionId") != null ? Long.valueOf(params.get("sessionId").toString()) : null;
            Long userId = params.get("userId") != null ? Long.valueOf(params.get("userId").toString()) : null;

            System.out.println("收到AI聊天请求，消息: " + message + ", sessionId: " + sessionId);

            // 获取或创建会话
            AiSession session;
            if (sessionId == null) {
                // 创建新会话
                session = new AiSession();
                session.setUserId(userId);
                session.setSessionId(System.currentTimeMillis() + "");
                session.setPlatform("pc");
                session.setTitle(message.length() > 20 ? message.substring(0, 20) + "..." : message);
                session.setLastMessage(message);
                session.setMessageCount(0);
                session.setIsManual(0);
                session.setStatus("active");
                sessionService.save(session);
                sessionId = session.getId();
            } else {
                session = sessionService.getById(sessionId);
                if (session == null) {
                    // 会话不存在，创建新的
                    session = new AiSession();
                    session.setUserId(userId);
                    session.setSessionId(sessionId + "");
                    session.setPlatform("pc");
                    session.setTitle(message.length() > 20 ? message.substring(0, 20) + "..." : message);
                    session.setLastMessage(message);
                    session.setMessageCount(0);
                    session.setIsManual(0);
                    session.setStatus("active");
                    sessionService.save(session);
                    sessionId = session.getId();
                }
            }

            // 保存用户消息
            AiMessage userMessage = new AiMessage();
            userMessage.setSessionId(sessionId);
            userMessage.setUserId(userId);
            userMessage.setRole("user");
            userMessage.setType("text");
            userMessage.setContent(message);
            userMessage.setIsRead(0);
            messageService.save(userMessage);

            // 获取AI回复
            String aiResponse;
            try {
                aiResponse = aiChatService.chat(message, new ArrayList<>());
            } catch (Exception e) {
                System.out.println("AI服务异常，返回默认回复");
                e.printStackTrace();
                aiResponse = "感谢您的咨询！我是公益平台的AI客服，很高兴为您服务。如果您有任何关于公益众筹、捐款、旧物捐赠等问题，请随时告诉我！";
            }

            // 保存AI回复
            AiMessage aiMessage = new AiMessage();
            aiMessage.setSessionId(sessionId);
            aiMessage.setUserId(userId);
            aiMessage.setRole("assistant");
            aiMessage.setType("text");
            aiMessage.setContent(aiResponse);
            aiMessage.setIsRead(0);
            messageService.save(aiMessage);

            // 更新会话信息
            session.setLastMessage(aiResponse);
            session.setMessageCount(session.getMessageCount() + 2);
            sessionService.updateById(session);

            Map<String, Object> result = new HashMap<>();
            result.put("sessionId", sessionId);
            result.put("message", aiResponse);
            return Result.success(result);
        } catch (Exception e) {
            System.out.println("AI聊天接口异常");
            e.printStackTrace();

            String defaultResponse = "感谢您的咨询！我是公益平台的AI客服，很高兴为您服务。如果您有任何关于公益众筹、捐款、旧物捐赠等问题，请随时告诉我！";

            Map<String, Object> result = new HashMap<>();
            result.put("sessionId", 1L);
            result.put("message", defaultResponse);
            return Result.success(result);
        }
    }

    @GetMapping("/chat/session/list")
    public Result<Page<AiSession>> getSessionList(@RequestParam(defaultValue = "1") Integer page,
                                                   @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<AiSession> pageParam = new Page<>(page, pageSize);
        LambdaQueryWrapper<AiSession> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(AiSession::getCreateTime);
        Page<AiSession> result = sessionService.page(pageParam, wrapper);
        return Result.success(result);
    }
}
