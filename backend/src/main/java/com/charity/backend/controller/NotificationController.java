package com.charity.backend.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.charity.backend.common.Result;
import com.charity.backend.entity.Notification;
import com.charity.backend.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notification")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    // 用户端：获取当前用户的通知列表
    @GetMapping("/user/list")
    public Result<Page<Notification>> getUserNotificationList(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Integer isRead
    ) {
        Long userId = 1L;
        if (authHeader != null && authHeader.contains("user-")) {
            try {
                userId = Long.parseLong(authHeader.replace("user-", ""));
            } catch (Exception e) {
                userId = 1L;
            }
        }
        System.out.println("获取用户通知列表，userId: " + userId);
        Page<Notification> pageParam = new Page<>(page, pageSize);
        LambdaQueryWrapper<Notification> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Notification::getUserId, userId);
        if (type != null && !type.isEmpty()) {
            wrapper.eq(Notification::getType, type);
        }
        if (isRead != null) {
            wrapper.eq(Notification::getIsRead, isRead);
        }
        wrapper.orderByDesc(Notification::getCreateTime);
        Page<Notification> result = notificationService.page(pageParam, wrapper);
        System.out.println("通知列表数量: " + result.getRecords().size());
        return Result.success(result);
    }

    // 用户端：获取未读通知数量
    @GetMapping("/user/unread-count")
    public Result<Long> getUnreadCount(@RequestHeader(value = "Authorization", required = false) String authHeader) {
        Long userId = 1L;
        if (authHeader != null && authHeader.contains("user-")) {
            try {
                userId = Long.parseLong(authHeader.replace("user-", ""));
            } catch (Exception e) {
                userId = 1L;
            }
        }
        LambdaQueryWrapper<Notification> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Notification::getUserId, userId);
        wrapper.eq(Notification::getIsRead, 0);
        long count = notificationService.count(wrapper);
        return Result.success(count);
    }

    // 用户端：标记通知为已读
    @PostMapping("/user/mark-read/{id}")
    public Result<Void> markAsRead(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @PathVariable Long id) {
        Notification notification = notificationService.getById(id);
        if (notification != null) {
            notification.setIsRead(1);
            notification.setReadTime(LocalDateTime.now());
            notificationService.updateById(notification);
        }
        return Result.success();
    }

    // 用户端：标记所有通知为已读
    @PostMapping("/user/mark-all-read")
    public Result<Void> markAllAsRead(@RequestHeader(value = "Authorization", required = false) String authHeader) {
        Long userId = 1L;
        if (authHeader != null && authHeader.contains("user-")) {
            try {
                userId = Long.parseLong(authHeader.replace("user-", ""));
            } catch (Exception e) {
                userId = 1L;
            }
        }
        LambdaQueryWrapper<Notification> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Notification::getUserId, userId);
        wrapper.eq(Notification::getIsRead, 0);
        List<Notification> notifications = notificationService.list(wrapper);
        for (Notification notification : notifications) {
            notification.setIsRead(1);
            notification.setReadTime(LocalDateTime.now());
        }
        notificationService.updateBatchById(notifications);
        return Result.success();
    }

    // 用户端：删除通知
    @DeleteMapping("/user/{id}")
    public Result<Void> deleteNotification(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @PathVariable Long id) {
        notificationService.removeById(id);
        return Result.success();
    }

    // 管理端：获取所有通知列表
    @GetMapping("/admin/list")
    public Result<Page<Notification>> getAdminNotificationList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Long userId
    ) {
        Page<Notification> pageParam = new Page<>(page, pageSize);
        LambdaQueryWrapper<Notification> wrapper = new LambdaQueryWrapper<>();
        if (type != null && !type.isEmpty()) {
            wrapper.eq(Notification::getType, type);
        }
        if (userId != null) {
            wrapper.eq(Notification::getUserId, userId);
        }
        wrapper.orderByDesc(Notification::getCreateTime);
        Page<Notification> result = notificationService.page(pageParam, wrapper);
        return Result.success(result);
    }

    // 管理端：发送通知（单个用户）
    @PostMapping("/admin/send")
    public Result<Void> sendNotification(@RequestBody Map<String, Object> params) {
        Long userId = Long.parseLong(params.get("userId").toString());
        String type = (String) params.get("type");
        String title = (String) params.get("title");
        String content = (String) params.get("content");
        Long relatedId = params.get("relatedId") != null ? Long.parseLong(params.get("relatedId").toString()) : null;
        String relatedType = (String) params.get("relatedType");

        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setType(type);
        notification.setTitle(title);
        notification.setContent(content);
        notification.setRelatedId(relatedId);
        notification.setRelatedType(relatedType);
        notification.setIsRead(0);
        notification.setCreateTime(LocalDateTime.now());
        notificationService.save(notification);

        return Result.success();
    }

    // 管理端：发送系统通知（所有用户）
    @PostMapping("/admin/send-all")
    public Result<Void> sendSystemNotification(@RequestBody Map<String, Object> params) {
        String title = (String) params.get("title");
        String content = (String) params.get("content");

        // 这里暂时简化，直接发送给用户ID 1-10
        for (long i = 1; i <= 10; i++) {
            Notification notification = new Notification();
            notification.setUserId(i);
            notification.setType("system");
            notification.setTitle(title);
            notification.setContent(content);
            notification.setIsRead(0);
            notification.setCreateTime(LocalDateTime.now());
            notificationService.save(notification);
        }

        return Result.success();
    }

    // 管理端：删除通知
    @DeleteMapping("/admin/{id}")
    public Result<Void> deleteNotificationAdmin(@PathVariable Long id) {
        notificationService.removeById(id);
        return Result.success();
    }

    // 内部方法：发送项目审核通知（供ProjectController调用）
    public void sendProjectAuditNotification(Long userId, String projectTitle, String status, String opinion) {
        String title, content;
        if ("approved".equals(status)) {
            title = "项目审核通过";
            content = "恭喜！您发起的项目【" + projectTitle + "】已通过审核，正式上线！";
        } else {
            title = "项目审核未通过";
            content = "很遗憾，您发起的项目【" + projectTitle + "】未通过审核。原因：" + opinion;
        }

        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setType("project_audit");
        notification.setTitle(title);
        notification.setContent(content);
        notification.setIsRead(0);
        notification.setCreateTime(LocalDateTime.now());
        notificationService.save(notification);
    }
}
