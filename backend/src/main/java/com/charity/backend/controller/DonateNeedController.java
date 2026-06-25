package com.charity.backend.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.charity.backend.common.Result;
import com.charity.backend.entity.DonateNeed;
import com.charity.backend.entity.DonateItem;
import com.charity.backend.service.DonateNeedService;
import com.charity.backend.service.DonateItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/donate-need")
public class DonateNeedController {

    @Autowired
    private DonateNeedService donateNeedService;

    @GetMapping("/list")
    public Result<Page<DonateNeed>> list(@RequestParam(defaultValue = "1") Integer page,
                                           @RequestParam(defaultValue = "10") Integer pageSize,
                                           @RequestParam(required = false) String category) {
        Page<DonateNeed> pageParam = new Page<>(page, pageSize);
        LambdaQueryWrapper<DonateNeed> wrapper = new LambdaQueryWrapper<>();
        if (category != null) {
            wrapper.eq(DonateNeed::getCategory, category);
        }
        wrapper.eq(DonateNeed::getStatus, "active");
        wrapper.orderByDesc(DonateNeed::getIsRecommend);
        wrapper.orderByDesc(DonateNeed::getCreateTime);
        Page<DonateNeed> result = donateNeedService.page(pageParam, wrapper);
        return Result.success(result);
    }

    @GetMapping("/enabled")
    public Result<List<DonateNeed>> getEnabled() {
        LambdaQueryWrapper<DonateNeed> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DonateNeed::getStatus, "active");
        wrapper.orderByDesc(DonateNeed::getIsRecommend);
        wrapper.orderByDesc(DonateNeed::getCreateTime);
        wrapper.last("LIMIT 10");
        List<DonateNeed> list = donateNeedService.list(wrapper);
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result<DonateNeed> getById(@PathVariable Long id) {
        DonateNeed donateNeed = donateNeedService.getById(id);
        return Result.success(donateNeed);
    }

    @PostMapping
    public Result<Void> save(@RequestBody DonateNeed donateNeed) {
        donateNeedService.save(donateNeed);
        return Result.success();
    }

    @PutMapping
    public Result<Void> update(@RequestBody DonateNeed donateNeed) {
        donateNeedService.updateById(donateNeed);
        return Result.success();
    }

    @Autowired
    private DonateItemService donateItemService;
    
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        donateNeedService.removeById(id);
        return Result.success();
    }
    
    @PostMapping("/donate")
    public Result<Void> submitDonation(@RequestBody Map<String, Object> params, @RequestHeader(value = "Authorization", required = false) String authHeader) {
        Long userId = 1L;
        if (authHeader != null && authHeader.contains("user-")) {
            try {
                userId = Long.parseLong(authHeader.replace("user-", ""));
            } catch (Exception e) {
                userId = 1L;
            }
        }
        
        System.out.println("=== 接收捐赠参数 ===");
        System.out.println("所有参数: " + params);
        System.out.println("category: " + params.get("category"));
        System.out.println("condition: " + params.get("condition"));
        
        DonateItem donateItem = new DonateItem();
        donateItem.setUserId(userId);
        donateItem.setNeedId(Long.parseLong(params.get("needId").toString()));
        donateItem.setTitle(params.get("itemName").toString());
        donateItem.setDescription(params.get("itemDesc").toString());
        donateItem.setQuantity(Integer.parseInt(params.get("quantity").toString()));
        donateItem.setReceiverName(params.get("donorName").toString());
        donateItem.setReceiverPhone(params.get("donorPhone").toString());
        donateItem.setStatus("pending");
        
        // 保存分类和成色
        if (params.containsKey("category") && params.get("category") != null) {
            donateItem.setCategory(params.get("category").toString());
            System.out.println("设置category: " + params.get("category"));
        }
        if (params.containsKey("condition") && params.get("condition") != null) {
            donateItem.setCondition(params.get("condition").toString());
            System.out.println("设置condition: " + params.get("condition"));
        }
        
        String shippingType = params.get("shippingType").toString();
        if ("self".equals(shippingType)) {
            donateItem.setExpressNo(params.get("trackingNo").toString());
        } else if ("pickup".equals(shippingType)) {
            donateItem.setAddress(params.get("pickupAddress").toString());
        }
        
        System.out.println("=== 准备保存捐赠对象 ===");
        System.out.println("DonateItem: " + donateItem);
        donateItemService.save(donateItem);
        System.out.println("=== 保存完成，ID: " + donateItem.getId());
        
        // 注意：这里不再立即更新需求的已收到数量，等审核通过后再更新
        
        return Result.success();
    }
}
