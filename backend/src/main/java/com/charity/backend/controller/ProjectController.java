package com.charity.backend.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.charity.backend.common.Result;
import com.charity.backend.entity.Project;
import com.charity.backend.entity.User;
import com.charity.backend.service.ProjectService;
import com.charity.backend.service.UserService;
import com.charity.backend.service.NotificationService;
import com.charity.backend.entity.Notification;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/project")
public class ProjectController {

    @Autowired
    private ProjectService projectService;

    @Autowired
    private UserService userService;

    @Autowired
    private NotificationService notificationService;

    @GetMapping("/list")
    public Result<Page<Map<String, Object>>> list(@RequestParam(defaultValue = "1") Integer page,
                                        @RequestParam(defaultValue = "12") Integer pageSize,
                                        @RequestParam(required = false) String status,
                                        @RequestParam(required = false) String auditStatus,
                                        @RequestParam(required = false) String category,
                                        @RequestParam(required = false, defaultValue = "newest") String sort,
                                        @RequestParam(required = false, defaultValue = "false") String isAdmin) {
        Page<Project> pageParam = new Page<>(page, pageSize);
        QueryWrapper<Project> wrapper = new QueryWrapper<>();
        
        if (status != null && !status.isEmpty()) {
            wrapper.eq("status", status);
        } else if (!"true".equals(isAdmin)) {
            wrapper.eq("status", "fundraising");
        }
        
        if (category != null && !category.isEmpty()) {
            wrapper.eq("category", category);
        }
        
        if ("most".equals(sort)) {
            wrapper.orderByDesc("current_amount");
        } else if ("progress".equals(sort)) {
            wrapper.orderByDesc("current_amount / target_amount");
        } else {
            wrapper.orderByDesc("create_time");
        }
        
        Page<Project> projectPage = projectService.page(pageParam, wrapper);
        System.out.println("==== 项目列表查询结果 ====");
        System.out.println("总数: " + projectPage.getTotal());
        System.out.println("当前页项目数: " + projectPage.getRecords().size());
        
        // 转换为包含发起人和剩余天数的数据
        Page<Map<String, Object>> resultPage = new Page<>(page, pageSize, projectPage.getTotal());
        List<Map<String, Object>> records = new ArrayList<>();
        
        for (Project project : projectPage.getRecords()) {
            System.out.println("项目: id=" + project.getId() + ", title=" + project.getTitle() + ", status=" + project.getStatus());
            Map<String, Object> record = new HashMap<>();
            
            // 手动复制所有字段，确保 id 不会丢
            record.put("id", project.getId());
            record.put("userId", project.getUserId());
            record.put("title", project.getTitle());
            record.put("category", project.getCategory());
            record.put("coverImage", project.getCoverImage());
            record.put("images", project.getImages());
            record.put("description", project.getDescription());
            record.put("targetAmount", project.getTargetAmount());
            record.put("currentAmount", project.getCurrentAmount());
            record.put("donorCount", project.getDonorCount());
            record.put("days", project.getDays());
            record.put("endTime", project.getEndTime());
            record.put("beneficiaryName", project.getBeneficiaryName());
            record.put("beneficiaryRelation", project.getBeneficiaryRelation());
            record.put("province", project.getProvince());
            record.put("city", project.getCity());
            record.put("district", project.getDistrict());
            record.put("address", project.getAddress());
            record.put("medicalCertificate", project.getMedicalCertificate());
            record.put("povertyCertificate", project.getPovertyCertificate());
            record.put("idCardFront", project.getIdCardFront());
            record.put("idCardBack", project.getIdCardBack());
            record.put("otherMaterials", project.getOtherMaterials());
            record.put("status", project.getStatus());
            record.put("auditOpinion", project.getAuditOpinion());
            record.put("auditTime", project.getAuditTime());
            record.put("auditorId", project.getAuditorId());
            record.put("isRecommend", project.getIsRecommend());
            record.put("isUrgent", project.getIsUrgent());
            record.put("viewCount", project.getViewCount());
            record.put("shareCount", project.getShareCount());
            record.put("likeCount", project.getLikeCount());
            record.put("createTime", project.getCreateTime());
            record.put("updateTime", project.getUpdateTime());
            
            // 添加发起人信息
            User sponsor = userService.getById(project.getUserId());
            if (sponsor != null) {
                record.put("sponsorName", sponsor.getNickname() != null ? sponsor.getNickname() : sponsor.getUsername());
                record.put("sponsorAvatar", sponsor.getAvatar());
            } else {
                record.put("sponsorName", "爱心用户");
                record.put("sponsorAvatar", "");
            }
            
            // 计算剩余天数
            if (project.getEndTime() != null) {
                LocalDateTime now = LocalDateTime.now();
                if (now.isBefore(project.getEndTime())) {
                    long days = java.time.temporal.ChronoUnit.DAYS.between(now.toLocalDate(), project.getEndTime().toLocalDate());
                    record.put("remainingDays", (int) days);
                } else {
                    record.put("remainingDays", 0);
                }
            } else {
                record.put("remainingDays", 0);
            }
            
            System.out.println("生成的记录: " + record);
            records.add(record);
        }
        
        resultPage.setRecords(records);
        return Result.success(resultPage);
    }

    @GetMapping("/{id}")
    public Result<Map<String, Object>> getById(@PathVariable Long id) {
        System.out.println("==== 收到项目详情查询请求 ====");
        System.out.println("请求参数ID: " + id);
        
        Project project = projectService.getById(id);
        System.out.println("数据库查询结果: " + (project != null ? project.getTitle() : "null"));
        
        if (project == null) {
            System.out.println("项目不存在，返回错误");
            return Result.error("项目不存在");
        }
        
        Map<String, Object> result = new HashMap<>();
        
        // 手动复制所有字段，和列表接口保持一致
        result.put("id", project.getId());
        result.put("userId", project.getUserId());
        result.put("title", project.getTitle());
        result.put("category", project.getCategory());
        result.put("coverImage", project.getCoverImage());
        result.put("images", project.getImages());
        result.put("description", project.getDescription());
        result.put("targetAmount", project.getTargetAmount());
        result.put("currentAmount", project.getCurrentAmount());
        result.put("donorCount", project.getDonorCount());
        result.put("days", project.getDays());
        result.put("endTime", project.getEndTime());
        result.put("beneficiaryName", project.getBeneficiaryName());
        result.put("beneficiaryRelation", project.getBeneficiaryRelation());
        result.put("province", project.getProvince());
        result.put("city", project.getCity());
        result.put("district", project.getDistrict());
        result.put("address", project.getAddress());
        result.put("medicalCertificate", project.getMedicalCertificate());
        result.put("povertyCertificate", project.getPovertyCertificate());
        result.put("idCardFront", project.getIdCardFront());
        result.put("idCardBack", project.getIdCardBack());
        result.put("otherMaterials", project.getOtherMaterials());
        result.put("status", project.getStatus());
        result.put("auditOpinion", project.getAuditOpinion());
        result.put("auditTime", project.getAuditTime());
        result.put("auditorId", project.getAuditorId());
        result.put("isRecommend", project.getIsRecommend());
        result.put("isUrgent", project.getIsUrgent());
        result.put("viewCount", project.getViewCount());
        result.put("shareCount", project.getShareCount());
        result.put("likeCount", project.getLikeCount());
        result.put("createTime", project.getCreateTime());
        result.put("updateTime", project.getUpdateTime());
        
        System.out.println("手动复制字段后的result: " + result);
        
        // 添加发起人信息
        User sponsor = userService.getById(project.getUserId());
        if (sponsor != null) {
            result.put("sponsorName", sponsor.getNickname() != null ? sponsor.getNickname() : sponsor.getUsername());
            result.put("sponsorAvatar", sponsor.getAvatar());
            result.put("initiator", sponsor.getNickname() != null ? sponsor.getNickname() : sponsor.getUsername());
        } else {
            result.put("sponsorName", "爱心用户");
            result.put("sponsorAvatar", "");
            result.put("initiator", "爱心用户");
        }
        
        // 计算剩余天数
        if (project.getEndTime() != null) {
            LocalDateTime now = LocalDateTime.now();
            if (now.isBefore(project.getEndTime())) {
                long days = java.time.temporal.ChronoUnit.DAYS.between(now.toLocalDate(), project.getEndTime().toLocalDate());
                result.put("remainingDays", (int) days);
            } else {
                result.put("remainingDays", 0);
            }
        } else {
            result.put("remainingDays", 0);
        }
        
        System.out.println("最终返回的result: " + result);
        System.out.println("==== 项目详情查询完成 ====");
        
        return Result.success(result);
    }

    @PostMapping
    public Result<String> save(@RequestBody Project project, @RequestHeader(value = "Authorization", required = false) String authHeader) {
        System.out.println("==== 收到创建项目请求 ====");
        System.out.println("接收到的项目数据:");
        System.out.println("title: " + project.getTitle());
        System.out.println("targetAmount: " + project.getTargetAmount());
        System.out.println("days: " + project.getDays());
        System.out.println("完整项目对象: " + project);
        
        // 设置默认用户 ID（实际应该从认证中获取）
        Long userId = 1L;
        if (authHeader != null && authHeader.contains("user-")) {
            try {
                userId = Long.parseLong(authHeader.replace("user-", ""));
            } catch (Exception e) {
                userId = 1L;
            }
        }
        
        // 设置项目初始状态
        project.setUserId(userId);
        project.setStatus("pending"); // 待审核
        project.setCurrentAmount(BigDecimal.ZERO);
        project.setDonorCount(0);
        project.setIsRecommend(0);
        project.setIsUrgent(0);
        project.setViewCount(0);
        project.setShareCount(0);
        project.setLikeCount(0);
        project.setDeleted(0);
        
        // 如果没有设置结束时间，根据筹款天数计算
        if (project.getEndTime() == null && project.getDays() != null) {
            project.setEndTime(LocalDateTime.now().plusDays(project.getDays()));
        }
        
        System.out.println("准备保存的项目: " + project);
        projectService.save(project);
        System.out.println("项目保存完成，ID: " + project.getId());
        System.out.println("保存后的targetAmount: " + project.getTargetAmount());
        
        return Result.success("项目提交成功，请等待审核");
    }

    @PutMapping
    public Result<Void> update(@RequestBody Project project) {
        projectService.updateById(project);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        projectService.removeById(id);
        return Result.success();
    }

    @PostMapping("/audit")
    public Result<Void> audit(@RequestBody Project project) {
        // 设置审核时间
        project.setAuditTime(LocalDateTime.now());
        projectService.updateById(project);
        
        // 发送审核通知
        Project dbProject = projectService.getById(project.getId());
        if (dbProject != null && dbProject.getUserId() != null) {
            sendProjectAuditNotification(
                dbProject.getId(),
                dbProject.getUserId(),
                dbProject.getTitle(),
                project.getStatus(),
                project.getAuditOpinion()
            );
        }
        
        return Result.success();
    }
    
    @PutMapping("/audit")
    public Result<Void> auditPut(@RequestBody Project project) {
        // 设置审核时间
        project.setAuditTime(LocalDateTime.now());
        projectService.updateById(project);
        
        // 发送审核通知
        Project dbProject = projectService.getById(project.getId());
        if (dbProject != null && dbProject.getUserId() != null) {
            sendProjectAuditNotification(
                dbProject.getId(),
                dbProject.getUserId(),
                dbProject.getTitle(),
                project.getStatus(),
                project.getAuditOpinion()
            );
        }
        
        return Result.success();
    }
    
    // 发送项目审核通知
    private void sendProjectAuditNotification(Long projectId, Long userId, String projectTitle, String status, String opinion) {
        String title, content;
        if ("approved".equals(status) || "fundraising".equals(status)) {
            title = "项目审核通过";
            content = "恭喜！您发起的项目【" + projectTitle + "】已通过审核，正式上线！";
        } else if ("pending".equals(status)) {
            title = "项目已退回";
            content = "您发起的项目【" + projectTitle + "】已被退回。原因：" + (opinion != null ? opinion : "请修改后重新提交");
        } else {
            title = "项目审核未通过";
            content = "很遗憾，您发起的项目【" + projectTitle + "】未通过审核。原因：" + (opinion != null ? opinion : "请完善项目信息后重新提交");
        }

        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setType("project_audit");
        notification.setTitle(title);
        notification.setContent(content);
        notification.setRelatedId(projectId);
        notification.setRelatedType("project");
        notification.setIsRead(0);
        notification.setCreateTime(LocalDateTime.now());
        notificationService.save(notification);
    }
}
