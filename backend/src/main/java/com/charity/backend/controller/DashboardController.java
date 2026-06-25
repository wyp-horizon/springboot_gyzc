package com.charity.backend.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.charity.backend.common.Result;
import com.charity.backend.entity.Donation;
import com.charity.backend.entity.Project;
import com.charity.backend.entity.User;
import com.charity.backend.service.DonationService;
import com.charity.backend.service.ProjectService;
import com.charity.backend.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    @Autowired
    private UserService userService;

    @Autowired
    private ProjectService projectService;

    @Autowired
    private DonationService donationService;

    private static final Map<String, String> CATEGORY_MAP = new HashMap<>();
    static {
        CATEGORY_MAP.put("disease", "医疗救助");
        CATEGORY_MAP.put("poverty", "扶贫助困");
        CATEGORY_MAP.put("disaster", "灾害救援");
        CATEGORY_MAP.put("education", "教育救助");
        CATEGORY_MAP.put("elderly", "养老救助");
        CATEGORY_MAP.put("other", "其他");
    }

    @GetMapping("/stats")
    public Result<Map<String, Object>> getStats(@RequestParam(required = false, defaultValue = "all") String period) {
        try {
            Map<String, Object> stats = new HashMap<>();

            LocalDateTime startTime = null;
            LocalDateTime endTime = null;

            if ("day".equals(period)) {
                startTime = LocalDate.now().atStartOfDay();
                endTime = LocalDate.now().atTime(LocalTime.MAX);
            } else if ("week".equals(period)) {
                LocalDate now = LocalDate.now();
                int dayOfWeek = now.getDayOfWeek().getValue();
                LocalDate monday = now.minusDays(dayOfWeek - 1);
                startTime = monday.atStartOfDay();
                endTime = monday.plusDays(6).atTime(LocalTime.MAX);
            } else if ("month".equals(period)) {
                LocalDate now = LocalDate.now();
                startTime = now.withDayOfMonth(1).atStartOfDay();
                endTime = now.withDayOfMonth(now.lengthOfMonth()).atTime(LocalTime.MAX);
            } else if ("year".equals(period)) {
                LocalDate now = LocalDate.now();
                startTime = now.withDayOfYear(1).atStartOfDay();
                endTime = now.withDayOfYear(now.lengthOfYear()).atTime(LocalTime.MAX);
            }

            System.out.println("=== Stats - period: " + period + " ===");
            System.out.println("startTime: " + startTime);
            System.out.println("endTime: " + endTime);

            LambdaQueryWrapper<User> userWrapper = new LambdaQueryWrapper<>();
            if (startTime != null && endTime != null) {
                userWrapper.between(User::getCreateTime, startTime, endTime);
            }
            long userCount = userService.count(userWrapper);
            System.out.println("userCount: " + userCount);

            LambdaQueryWrapper<Project> projectWrapper = new LambdaQueryWrapper<>();
            if (startTime != null && endTime != null) {
                projectWrapper.between(Project::getCreateTime, startTime, endTime);
            }
            long projectCount = projectService.count(projectWrapper);
            System.out.println("projectCount: " + projectCount);

            LambdaQueryWrapper<Donation> donationWrapper = new LambdaQueryWrapper<>();
            donationWrapper.eq(Donation::getPayStatus, "paid");
            if (startTime != null && endTime != null) {
                donationWrapper.isNotNull(Donation::getPayTime);
                donationWrapper.between(Donation::getPayTime, startTime, endTime);
            } else {
                donationWrapper.isNotNull(Donation::getPayTime);
            }
            List<Donation> donations = donationService.list(donationWrapper);
            
            System.out.println("=== Donations found in period: " + donations.size() + " ===");
            int i = 0;
            for (Donation d : donations) {
                if (i < 10) {
                    System.out.println("Donation " + i + ": id=" + d.getId() + ", payTime=" + d.getPayTime() + ", amount=" + d.getAmount());
                }
                i++;
            }
            if (donations.size() > 10) {
                System.out.println("... and " + (donations.size() - 10) + " more");
            }
            
            BigDecimal totalAmount = BigDecimal.ZERO;
            int validDonations = 0;
            for (Donation donation : donations) {
                if (donation != null && donation.getAmount() != null && donation.getPayTime() != null) {
                    totalAmount = totalAmount.add(donation.getAmount());
                    validDonations++;
                }
            }
            System.out.println("validDonations: " + validDonations);
            System.out.println("totalAmount: " + totalAmount);

            stats.put("totalUsers", userCount);
            stats.put("totalProjects", projectCount);
            stats.put("totalAmount", totalAmount);
            stats.put("totalDonations", validDonations);

            return Result.success(stats);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/chart-data")
    public Result<Map<String, Object>> getChartData(@RequestParam(required = false, defaultValue = "all") String period) {
        try {
            Map<String, Object> result = new HashMap<>();

            LocalDateTime startTime = null;
            LocalDateTime endTime = null;

            if ("day".equals(period)) {
                startTime = LocalDate.now().atStartOfDay();
                endTime = LocalDate.now().atTime(LocalTime.MAX);
            } else if ("week".equals(period)) {
                LocalDate now = LocalDate.now();
                int dayOfWeek = now.getDayOfWeek().getValue();
                LocalDate monday = now.minusDays(dayOfWeek - 1);
                startTime = monday.atStartOfDay();
                endTime = monday.plusDays(6).atTime(LocalTime.MAX);
            } else if ("month".equals(period)) {
                LocalDate now = LocalDate.now();
                startTime = now.withDayOfMonth(1).atStartOfDay();
                endTime = now.withDayOfMonth(now.lengthOfMonth()).atTime(LocalTime.MAX);
            } else if ("year".equals(period)) {
                LocalDate now = LocalDate.now();
                startTime = now.withDayOfYear(1).atStartOfDay();
                endTime = now.withDayOfYear(now.lengthOfYear()).atTime(LocalTime.MAX);
            }

            LambdaQueryWrapper<Donation> donateWrapper = new LambdaQueryWrapper<>();
            donateWrapper.eq(Donation::getPayStatus, "paid");
            if (startTime != null && endTime != null) {
                donateWrapper.isNotNull(Donation::getPayTime);
                donateWrapper.between(Donation::getPayTime, startTime, endTime);
            } else {
                donateWrapper.isNotNull(Donation::getPayTime);
            }
            List<Donation> donations = donationService.list(donateWrapper);

            Map<String, BigDecimal> trendMap = new LinkedHashMap<>();
            if ("day".equals(period)) {
                for (int i = 0; i < 24; i++) {
                    String hour = String.format("%02d:00", i);
                    trendMap.put(hour, BigDecimal.ZERO);
                }
            } else if ("week".equals(period)) {
                LocalDate now = LocalDate.now();
                int dayOfWeek = now.getDayOfWeek().getValue();
                LocalDate monday = now.minusDays(dayOfWeek - 1);
                for (int i = 0; i < 7; i++) {
                    LocalDate date = monday.plusDays(i);
                    String label = date.format(DateTimeFormatter.ofPattern("MM-dd"));
                    trendMap.put(label, BigDecimal.ZERO);
                }
            } else if ("month".equals(period)) {
                for (int i = 0; i < 4; i++) {
                    String weekLabel = "第" + (i + 1) + "周";
                    trendMap.put(weekLabel, BigDecimal.ZERO);
                }
            } else {
                for (int i = 1; i <= 12; i++) {
                    String monthLabel = i + "月";
                    trendMap.put(monthLabel, BigDecimal.ZERO);
                }
            }

            for (Donation donation : donations) {
                if (donation == null || donation.getPayTime() == null) {
                    continue;
                }
                String key;
                if ("day".equals(period)) {
                    key = donation.getPayTime().format(DateTimeFormatter.ofPattern("HH:00"));
                } else if ("week".equals(period)) {
                    key = donation.getPayTime().format(DateTimeFormatter.ofPattern("MM-dd"));
                } else if ("month".equals(period)) {
                    int dayOfMonth = donation.getPayTime().getDayOfMonth();
                    int weekIndex = (dayOfMonth - 1) / 7;
                    weekIndex = Math.min(weekIndex, 3);
                    key = "第" + (weekIndex + 1) + "周";
                } else {
                    int month = donation.getPayTime().getMonthValue();
                    key = month + "月";
                }

                BigDecimal amount = donation.getAmount() != null ? donation.getAmount() : BigDecimal.ZERO;
                if (trendMap.containsKey(key)) {
                    trendMap.put(key, trendMap.get(key).add(amount));
                }
            }

            List<String> trendLabels = new ArrayList<>(trendMap.keySet());
            List<Double> trendData = new ArrayList<>();
            for (BigDecimal bd : trendMap.values()) {
                trendData.add(bd.doubleValue());
            }

            Map<String, Long> categoryMap = new LinkedHashMap<>();
            categoryMap.put("医疗救助", 0L);
            categoryMap.put("扶贫助困", 0L);
            categoryMap.put("灾害救援", 0L);
            categoryMap.put("教育救助", 0L);
            categoryMap.put("养老救助", 0L);
            categoryMap.put("其他", 0L);

            List<Long> projectIds = new ArrayList<>();
            for (Donation donation : donations) {
                if (donation.getProjectId() != null && !projectIds.contains(donation.getProjectId())) {
                    projectIds.add(donation.getProjectId());
                }
            }

            if (!projectIds.isEmpty()) {
                LambdaQueryWrapper<Project> projectWrapper = new LambdaQueryWrapper<>();
                projectWrapper.in(Project::getId, projectIds);
                List<Project> projects = projectService.list(projectWrapper);

                Map<Long, String> projectCategoryMap = new HashMap<>();
                for (Project project : projects) {
                    projectCategoryMap.put(project.getId(), project.getCategory());
                }

                for (Donation donation : donations) {
                    if (donation == null || donation.getProjectId() == null) {
                        continue;
                    }
                    Long projectId = donation.getProjectId();
                    String category = projectCategoryMap.getOrDefault(projectId, "other");
                    String chineseCategory = CATEGORY_MAP.getOrDefault(category, "其他");
                    categoryMap.put(chineseCategory, categoryMap.get(chineseCategory) + 1);
                }
            }

            List<String> categoryLabels = new ArrayList<>(categoryMap.keySet());
            List<Long> categoryData = new ArrayList<>(categoryMap.values());

            result.put("trendLabels", trendLabels);
            result.put("trendData", trendData);
            result.put("categoryLabels", categoryLabels);
            result.put("categoryData", categoryData);

            return Result.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error(e.getMessage());
        }
    }
}
