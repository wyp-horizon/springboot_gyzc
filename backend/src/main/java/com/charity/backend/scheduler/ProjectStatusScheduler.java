package com.charity.backend.scheduler;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.charity.backend.entity.Notification;
import com.charity.backend.entity.Project;
import com.charity.backend.service.NotificationService;
import com.charity.backend.service.ProjectService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class ProjectStatusScheduler {

    @Autowired
    private ProjectService projectService;

    @Autowired
    private NotificationService notificationService;

    @Scheduled(cron = "0 0 0 * * ?")
    public void checkAndUpdateExpiredProjects() {
        System.out.println("==== 定时任务：检查到期项目 ====");
        
        LocalDateTime now = LocalDateTime.now();
        
        LambdaQueryWrapper<Project> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Project::getStatus, "fundraising")
               .le(Project::getEndTime, now);
        
        List<Project> expiredProjects = projectService.list(wrapper);
        
        System.out.println("找到 " + expiredProjects.size() + " 个到期项目");
        
        for (Project project : expiredProjects) {
            project.setStatus("ended");
            projectService.updateById(project);
            
            sendProjectEndNotification(project);
            
            System.out.println("项目 [" + project.getTitle() + "] 已更新为已结束状态");
        }
        
        System.out.println("==== 定时任务：检查到期项目完成 ====");
    }

    private void sendProjectEndNotification(Project project) {
        if (project.getUserId() == null) {
            return;
        }
        
        Notification notification = new Notification();
        notification.setUserId(project.getUserId());
        notification.setType("project_end");
        notification.setTitle("项目筹款结束");
        notification.setContent("您发起的项目【" + project.getTitle() + "】筹款时间已结束。");
        notification.setRelatedId(project.getId());
        notification.setRelatedType("project");
        notification.setIsRead(0);
        notification.setCreateTime(LocalDateTime.now());
        
        notificationService.save(notification);
    }
}