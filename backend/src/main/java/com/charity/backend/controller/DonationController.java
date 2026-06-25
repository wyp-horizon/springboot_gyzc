package com.charity.backend.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.charity.backend.common.Result;
import com.charity.backend.entity.Donation;
import com.charity.backend.entity.Notification;
import com.charity.backend.entity.Project;
import com.charity.backend.service.DonationService;
import com.charity.backend.service.NotificationService;
import com.charity.backend.service.ProjectService;
import com.charity.backend.utils.ThankYouLetterGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@RestController
@RequestMapping("/api/donation")
public class DonationController {

    @Autowired
    private DonationService donationService;

    @Autowired
    private ProjectService projectService;

    @Autowired
    private NotificationService notificationService;

    @GetMapping("/list")
    public Result<Page<Donation>> list(@RequestParam(defaultValue = "1") Integer page,
                                        @RequestParam(defaultValue = "10") Integer pageSize,
                                        @RequestParam(required = false) Long projectId) {
        Page<Donation> pageParam = new Page<>(page, pageSize);
        LambdaQueryWrapper<Donation> wrapper = new LambdaQueryWrapper<>();
        if (projectId != null) {
            wrapper.eq(Donation::getProjectId, projectId);
        }
        wrapper.orderByDesc(Donation::getCreateTime);
        Page<Donation> result = donationService.page(pageParam, wrapper);
        return Result.success(result);
    }

    @GetMapping("/project/{projectId}")
    public Result<List<Donation>> getByProjectId(@PathVariable Long projectId) {
        LambdaQueryWrapper<Donation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Donation::getProjectId, projectId);
        wrapper.orderByDesc(Donation::getCreateTime);
        wrapper.last("LIMIT 10");
        List<Donation> list = donationService.list(wrapper);
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result<Donation> getById(@PathVariable Long id) {
        Donation donation = donationService.getById(id);
        return Result.success(donation);
    }

    @PostMapping
    @Transactional
    public Result<Void> save(@RequestBody Donation donation) {
        donationService.save(donation);

        if (donation.getProjectId() != null && donation.getAmount() != null) {
            Project project = projectService.getById(donation.getProjectId());
            if (project != null) {
                if (project.getCurrentAmount() == null) {
                    project.setCurrentAmount(BigDecimal.ZERO);
                }
                project.setCurrentAmount(project.getCurrentAmount().add(donation.getAmount()));
                
                if (project.getDonorCount() == null) {
                    project.setDonorCount(0);
                }
                project.setDonorCount(project.getDonorCount() + 1);
                
                projectService.updateById(project);
                
                // 发送感谢信通知
                if (donation.getUserId() != null) {
                    String category = project.getCategory() != null ? project.getCategory() : "other";
                    String thankYouTitle = ThankYouLetterGenerator.generateThankYouTitle();
                    String thankYouContent = ThankYouLetterGenerator.generateThankYouLetter(category);
                    
                    Notification notification = new Notification();
                    notification.setUserId(donation.getUserId());
                    notification.setType("donation_complete");
                    notification.setTitle(thankYouTitle);
                    notification.setContent(thankYouContent);
                    notification.setRelatedId(donation.getId());
                    notification.setRelatedType("donation");
                    notification.setIsRead(0);
                    notification.setCreateTime(LocalDateTime.now());
                    notificationService.save(notification);
                }
            }
        }
        
        return Result.success();
    }

    @PutMapping
    public Result<Void> update(@RequestBody Donation donation) {
        donationService.updateById(donation);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        donationService.removeById(id);
        return Result.success();
    }

    @GetMapping("/export")
    public Result<List<Donation>> export(@RequestParam String period) {
        LambdaQueryWrapper<Donation> wrapper = new LambdaQueryWrapper<>();
        LocalDateTime now = LocalDateTime.now();
        
        switch (period) {
            case "day":
                LocalDateTime startOfDay = now.with(LocalTime.MIN);
                LocalDateTime endOfDay = now.with(LocalTime.MAX);
                wrapper.between(Donation::getCreateTime, startOfDay, endOfDay);
                break;
            case "week":
                LocalDateTime startOfWeek = now.minusDays(now.getDayOfWeek().getValue() - 1).with(LocalTime.MIN);
                LocalDateTime endOfWeek = now.plusDays(7 - now.getDayOfWeek().getValue()).with(LocalTime.MAX);
                wrapper.between(Donation::getCreateTime, startOfWeek, endOfWeek);
                break;
            case "month":
                LocalDateTime startOfMonth = now.withDayOfMonth(1).with(LocalTime.MIN);
                LocalDateTime endOfMonth = now.withDayOfMonth(now.toLocalDate().lengthOfMonth()).with(LocalTime.MAX);
                wrapper.between(Donation::getCreateTime, startOfMonth, endOfMonth);
                break;
            case "year":
                LocalDateTime startOfYear = now.withDayOfYear(1).with(LocalTime.MIN);
                LocalDateTime endOfYear = now.withDayOfYear(now.toLocalDate().lengthOfYear()).with(LocalTime.MAX);
                wrapper.between(Donation::getCreateTime, startOfYear, endOfYear);
                break;
            default:
                break;
        }
        
        wrapper.orderByDesc(Donation::getCreateTime);
        List<Donation> list = donationService.list(wrapper);
        return Result.success(list);
    }
}
