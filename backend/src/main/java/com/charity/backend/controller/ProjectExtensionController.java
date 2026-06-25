package com.charity.backend.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.charity.backend.common.Result;
import com.charity.backend.entity.Project;
import com.charity.backend.entity.ProjectExtension;
import com.charity.backend.service.ProjectExtensionService;
import com.charity.backend.service.ProjectService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/project-extension")
public class ProjectExtensionController {

    @Autowired
    private ProjectExtensionService projectExtensionService;

    @Autowired
    private ProjectService projectService;

    // 提交延期申请
    @PostMapping("/apply")
    public Result<String> applyExtension(@RequestHeader(value = "Authorization", required = false) String authHeader,
                                          @RequestBody Map<String, Object> params) {
        Long userId = 1L;
        if (authHeader != null && authHeader.contains("user-")) {
            try {
                userId = Long.parseLong(authHeader.replace("user-", ""));
            } catch (Exception e) {
                userId = 1L;
            }
        }

        Long projectId = Long.valueOf(params.get("projectId").toString());
        Integer extensionDays = Integer.valueOf(params.get("extensionDays").toString());
        String reason = params.get("reason") != null ? params.get("reason").toString() : "";

        // 检查项目是否存在且属于当前用户
        Project project = projectService.getById(projectId);
        if (project == null) {
            return Result.error("项目不存在");
        }
        if (!project.getUserId().equals(userId)) {
            return Result.error("无权操作该项目");
        }

        // 检查是否已有待审核的申请
        LambdaQueryWrapper<ProjectExtension> checkWrapper = new LambdaQueryWrapper<>();
        checkWrapper.eq(ProjectExtension::getProjectId, projectId);
        checkWrapper.eq(ProjectExtension::getStatus, "pending");
        ProjectExtension existing = projectExtensionService.getOne(checkWrapper);
        if (existing != null) {
            return Result.error("已有待审核的延期申请");
        }

        ProjectExtension extension = new ProjectExtension();
        extension.setProjectId(projectId);
        extension.setUserId(userId);
        extension.setExtensionDays(extensionDays);
        extension.setReason(reason);
        extension.setStatus("pending");

        projectExtensionService.save(extension);

        return Result.success("延期申请提交成功，等待审核");
    }

    // 获取用户的延期申请列表
    @GetMapping("/my-list")
    public Result<Page<ProjectExtension>> getMyList(@RequestHeader(value = "Authorization", required = false) String authHeader,
                                                    @RequestParam(defaultValue = "1") Integer page,
                                                    @RequestParam(defaultValue = "10") Integer pageSize) {
        Long userId = 1L;
        if (authHeader != null && authHeader.contains("user-")) {
            try {
                userId = Long.parseLong(authHeader.replace("user-", ""));
            } catch (Exception e) {
                userId = 1L;
            }
        }

        Page<ProjectExtension> pageParam = new Page<>(page, pageSize);
        LambdaQueryWrapper<ProjectExtension> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProjectExtension::getUserId, userId);
        wrapper.orderByDesc(ProjectExtension::getCreateTime);

        Page<ProjectExtension> result = projectExtensionService.page(pageParam, wrapper);
        return Result.success(result);
    }

    // 管理员获取延期申请列表
    @GetMapping("/admin-list")
    public Result<Page<ProjectExtension>> getAdminList(@RequestParam(defaultValue = "1") Integer page,
                                                       @RequestParam(defaultValue = "10") Integer pageSize,
                                                       @RequestParam(required = false) String status) {
        Page<ProjectExtension> pageParam = new Page<>(page, pageSize);
        LambdaQueryWrapper<ProjectExtension> wrapper = new LambdaQueryWrapper<>();
        if (status != null && !status.isEmpty()) {
            wrapper.eq(ProjectExtension::getStatus, status);
        }
        wrapper.orderByDesc(ProjectExtension::getCreateTime);

        Page<ProjectExtension> result = projectExtensionService.page(pageParam, wrapper);
        return Result.success(result);
    }

    // 获取延期申请详情
    @GetMapping("/{id}")
    public Result<ProjectExtension> getDetail(@PathVariable Long id) {
        ProjectExtension extension = projectExtensionService.getById(id);
        if (extension == null) {
            return Result.error("申请不存在");
        }
        return Result.success(extension);
    }

    // 管理员审核延期申请
    @PostMapping("/audit")
    public Result<String> auditExtension(@RequestBody Map<String, Object> params) {
        Long id = Long.valueOf(params.get("id").toString());
        String status = params.get("status").toString();
        String opinion = params.get("opinion") != null ? params.get("opinion").toString() : "";

        ProjectExtension extension = projectExtensionService.getById(id);
        if (extension == null) {
            return Result.error("申请不存在");
        }
        if (!"pending".equals(extension.getStatus())) {
            return Result.error("该申请已审核");
        }

        extension.setStatus(status);
        extension.setAuditOpinion(opinion);
        extension.setAuditTime(LocalDateTime.now());
        extension.setAuditorId(1L); // 暂时固定管理员ID

        // 如果审核通过，更新项目的结束时间
        if ("approved".equals(status)) {
            Project project = projectService.getById(extension.getProjectId());
            if (project != null) {
                LocalDateTime newEndTime = project.getEndTime().plusDays(extension.getExtensionDays());
                project.setEndTime(newEndTime);
                projectService.updateById(project);
            }
        }

        projectExtensionService.updateById(extension);

        return Result.success("审核成功");
    }
}
