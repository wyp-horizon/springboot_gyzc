package com.charity.backend.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.charity.backend.common.Result;
import com.charity.backend.entity.DonateItem;
import com.charity.backend.entity.DonateNeed;
import com.charity.backend.entity.Notification;
import com.charity.backend.service.DonateItemService;
import com.charity.backend.service.DonateNeedService;
import com.charity.backend.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/donate-item")
public class DonateItemController {

    @Autowired
    private DonateItemService donateItemService;
    
    @Autowired
    private DonateNeedService donateNeedService;
    
    @Autowired
    private NotificationService notificationService;

    @GetMapping("/list")
    public Result<Page<DonateItem>> list(@RequestParam(defaultValue = "1") Integer page,
                                            @RequestParam(defaultValue = "10") Integer pageSize,
                                            @RequestParam(required = false) String status,
                                            @RequestParam(required = false) String category) {
        Page<DonateItem> pageParam = new Page<>(page, pageSize);
        LambdaQueryWrapper<DonateItem> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(DonateItem::getStatus, status);
        }
        if (category != null) {
            wrapper.eq(DonateItem::getCategory, category);
        }
        wrapper.orderByDesc(DonateItem::getCreateTime);
        Page<DonateItem> result = donateItemService.page(pageParam, wrapper);
        return Result.success(result);
    }
    
    // 用户端：获取当前用户的捐赠记录
    @GetMapping("/user/list")
    public Result<Page<DonateItem>> getUserDonateList(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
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
        
        Page<DonateItem> pageParam = new Page<>(page, pageSize);
        LambdaQueryWrapper<DonateItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DonateItem::getUserId, userId);
        wrapper.orderByDesc(DonateItem::getCreateTime);
        Page<DonateItem> result = donateItemService.page(pageParam, wrapper);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<DonateItem> getById(@PathVariable Long id) {
        DonateItem donateItem = donateItemService.getById(id);
        return Result.success(donateItem);
    }

    @PutMapping
    public Result<Void> update(@RequestBody DonateItem donateItem) {
        donateItemService.updateById(donateItem);
        return Result.success();
    }

    @PostMapping("/audit")
    public Result<Void> audit(@RequestBody DonateItem donateItem) {
        donateItem.setAuditTime(LocalDateTime.now());
        
        DonateItem existingItem = donateItemService.getById(donateItem.getId());
        if (existingItem != null) {
            existingItem.setAuditTime(LocalDateTime.now());
            existingItem.setAuditOpinion(donateItem.getAuditOpinion());
            existingItem.setStatus(donateItem.getStatus());
            
            donateItemService.updateById(existingItem);
            
            // 发送通知
            String title, content;
            if ("approved".equals(donateItem.getStatus())) {
                title = "捐赠审核通过";
                content = "恭喜！您的捐赠【" + existingItem.getTitle() + "】已通过审核！请尽快发货。";
                
                // 审核通过后，更新需求的已收到数量
                if (existingItem.getNeedId() != null) {
                    DonateNeed need = donateNeedService.getById(existingItem.getNeedId());
                    if (need != null) {
                        if (need.getReceivedQuantity() == null) {
                            need.setReceivedQuantity(0);
                        }
                        need.setReceivedQuantity(need.getReceivedQuantity() + existingItem.getQuantity());
                        donateNeedService.updateById(need);
                    }
                }
            } else if ("rejected".equals(donateItem.getStatus())) {
                title = "捐赠审核未通过";
                content = "很遗憾，您的捐赠【" + existingItem.getTitle() + "】未通过审核。原因：" + donateItem.getAuditOpinion();
            } else {
                return Result.success();
            }
            
            Notification notification = new Notification();
            notification.setUserId(existingItem.getUserId());
            notification.setType("donation_audit");
            notification.setTitle(title);
            notification.setContent(content);
            notification.setRelatedId(existingItem.getId());
            notification.setRelatedType("donation");
            notification.setIsRead(0);
            notification.setCreateTime(LocalDateTime.now());
            notificationService.save(notification);
        } else {
            donateItemService.updateById(donateItem);
        }
        
        return Result.success();
    }
    
    // 用户端：发货
    @PostMapping("/user/ship")
    public Result<Void> userShip(@RequestBody DonateItem donateItem, @RequestHeader(value = "Authorization", required = false) String authHeader) {
        DonateItem existingItem = donateItemService.getById(donateItem.getId());
        if (existingItem != null) {
            existingItem.setExpressCompany(donateItem.getExpressCompany());
            existingItem.setExpressNo(donateItem.getExpressNo());
            existingItem.setStatus("shipped");
            donateItemService.updateById(existingItem);
            
            // 发送通知
            Notification notification = new Notification();
            notification.setUserId(existingItem.getUserId());
            notification.setType("donation");
            notification.setTitle("捐赠已发货");
            notification.setContent("您的捐赠【" + existingItem.getTitle() + "】已发货！物流单号：" + donateItem.getExpressNo());
            notification.setRelatedId(existingItem.getId());
            notification.setRelatedType("donation");
            notification.setIsRead(0);
            notification.setCreateTime(LocalDateTime.now());
            notificationService.save(notification);
        }
        return Result.success();
    }

    // 管理员收货
    @PostMapping("/collect")
    public Result<Void> collect(@RequestBody DonateItem donateItem) {
        DonateItem existingItem = donateItemService.getById(donateItem.getId());
        if (existingItem != null) {
            existingItem.setStatus("collecting");
            donateItemService.updateById(existingItem);
        }
        return Result.success();
    }

    @PostMapping("/sorting")
    public Result<Void> sorting(@RequestBody DonateItem donateItem) {
        DonateItem existingItem = donateItemService.getById(donateItem.getId());
        if (existingItem != null) {
            existingItem.setSortingTime(LocalDateTime.now());
            existingItem.setStatus("sorting");
            donateItemService.updateById(existingItem);
        }
        return Result.success();
    }

    @PostMapping("/deliver")
    public Result<Void> deliver(@RequestBody DonateItem donateItem) {
        DonateItem existingItem = donateItemService.getById(donateItem.getId());
        if (existingItem != null) {
            existingItem.setDeliverTime(LocalDateTime.now());
            existingItem.setExpressCompany(donateItem.getExpressCompany());
            existingItem.setExpressNo(donateItem.getExpressNo());
            existingItem.setStatus("delivering");
            donateItemService.updateById(existingItem);
        }
        return Result.success();
    }

    @PostMapping("/receive")
    public Result<Void> receive(@RequestBody DonateItem donateItem) {
        DonateItem existingItem = donateItemService.getById(donateItem.getId());
        if (existingItem != null) {
            existingItem.setReceiveTime(LocalDateTime.now());
            existingItem.setStatus("completed");
            donateItemService.updateById(existingItem);
            
            // 发送通知
            Notification notification = new Notification();
            notification.setUserId(existingItem.getUserId());
            notification.setType("donation");
            notification.setTitle("捐赠已完成");
            notification.setContent("您的捐赠【" + existingItem.getTitle() + "】已成功完成！感谢您的爱心！");
            notification.setRelatedId(existingItem.getId());
            notification.setRelatedType("donation");
            notification.setIsRead(0);
            notification.setCreateTime(LocalDateTime.now());
            notificationService.save(notification);
        }
        return Result.success();
    }

    @GetMapping("/logistics/{id}")
    public Result<Map<String, Object>> getLogistics(@PathVariable Long id) {
        DonateItem donateItem = donateItemService.getById(id);
        if (donateItem == null) {
            return Result.error("捐赠记录不存在");
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("expressCompany", donateItem.getExpressCompany());
        result.put("expressNo", donateItem.getExpressNo());
        result.put("status", donateItem.getStatus());
        
        List<Map<String, Object>> traces = new ArrayList<>();
        
        // 根据状态动态生成物流信息
        if (donateItem.getCreateTime() != null) {
            Map<String, Object> trace1 = new HashMap<>();
            trace1.put("time", donateItem.getCreateTime().toString());
            trace1.put("status", "提交成功");
            trace1.put("desc", "您的捐赠申请已提交，等待审核");
            traces.add(trace1);
        }
        
        if (donateItem.getAuditTime() != null) {
            if ("approved".equals(donateItem.getStatus()) || 
                "shipped".equals(donateItem.getStatus()) || 
                "collecting".equals(donateItem.getStatus()) || 
                "sorting".equals(donateItem.getStatus()) || 
                "delivering".equals(donateItem.getStatus()) || 
                "completed".equals(donateItem.getStatus())) {
                Map<String, Object> trace2 = new HashMap<>();
                trace2.put("time", donateItem.getAuditTime().toString());
                trace2.put("status", "审核通过");
                trace2.put("desc", "您的捐赠已通过审核，请尽快发货");
                traces.add(trace2);
            }
        }
        
        // 用户发货
        if ("shipped".equals(donateItem.getStatus()) || 
            "collecting".equals(donateItem.getStatus()) || 
            "sorting".equals(donateItem.getStatus()) || 
            "delivering".equals(donateItem.getStatus()) || 
            "completed".equals(donateItem.getStatus())) {
            if (donateItem.getExpressNo() != null && !donateItem.getExpressNo().isEmpty()) {
                Map<String, Object> trace3 = new HashMap<>();
                trace3.put("time", LocalDateTime.now().toString());
                trace3.put("status", "已发货");
                trace3.put("desc", "您已成功发货，快递单号：" + donateItem.getExpressNo());
                traces.add(trace3);
            }
        }
        
        // 管理员收货
        if ("collecting".equals(donateItem.getStatus()) || 
            "sorting".equals(donateItem.getStatus()) || 
            "delivering".equals(donateItem.getStatus()) || 
            "completed".equals(donateItem.getStatus())) {
            Map<String, Object> trace4 = new HashMap<>();
            trace4.put("time", donateItem.getReceiveTime() != null ? donateItem.getReceiveTime().toString() : LocalDateTime.now().toString());
            trace4.put("status", "已收货");
            trace4.put("desc", "管理员已收到您的捐赠");
            traces.add(trace4);
        }
        
        // 分拣中
        if ("sorting".equals(donateItem.getStatus()) || 
            "delivering".equals(donateItem.getStatus()) || 
            "completed".equals(donateItem.getStatus())) {
            Map<String, Object> trace5 = new HashMap<>();
            trace5.put("time", donateItem.getSortingTime() != null ? donateItem.getSortingTime().toString() : LocalDateTime.now().toString());
            trace5.put("status", "分拣中");
            trace5.put("desc", "您的捐赠正在分拣中");
            traces.add(trace5);
        }
        
        // 运送中
        if ("delivering".equals(donateItem.getStatus()) || 
            "completed".equals(donateItem.getStatus())) {
            Map<String, Object> trace6 = new HashMap<>();
            trace6.put("time", donateItem.getDeliverTime() != null ? donateItem.getDeliverTime().toString() : LocalDateTime.now().toString());
            trace6.put("status", "运送中");
            trace6.put("desc", "您的捐赠正在运送给需要的人");
            traces.add(trace6);
        }
        
        // 已完成
        if ("completed".equals(donateItem.getStatus())) {
            Map<String, Object> trace7 = new HashMap<>();
            trace7.put("time", donateItem.getReceiveTime() != null ? donateItem.getReceiveTime().toString() : LocalDateTime.now().toString());
            trace7.put("status", "已完成");
            trace7.put("desc", "您的捐赠已成功送到需要的人手中！感谢您的爱心");
            traces.add(trace7);
        }
        
        result.put("traces", traces);
        return Result.success(result);
    }
}
