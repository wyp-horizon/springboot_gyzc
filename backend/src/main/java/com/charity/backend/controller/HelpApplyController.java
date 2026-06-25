package com.charity.backend.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.charity.backend.common.Result;
import com.charity.backend.entity.HelpApply;
import com.charity.backend.service.HelpApplyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/help-apply")
public class HelpApplyController {

    @Autowired
    private HelpApplyService helpApplyService;

    @PostMapping
    public Result<Void> create(@RequestBody HelpApply helpApply) {
        helpApply.setStatus("pending");
        helpApply.setCreateTime(java.time.LocalDateTime.now());
        helpApplyService.save(helpApply);
        return Result.success();
    }

    @GetMapping("/list")
    public Result<Page<HelpApply>> list(@RequestParam(defaultValue = "1") Integer page,
                                          @RequestParam(defaultValue = "10") Integer pageSize,
                                          @RequestParam(required = false) String status,
                                          @RequestParam(required = false) String type) {
        Page<HelpApply> pageParam = new Page<>(page, pageSize);
        LambdaQueryWrapper<HelpApply> wrapper = new LambdaQueryWrapper<>();
        if (status != null && !status.isEmpty()) {
            wrapper.eq(HelpApply::getStatus, status);
        }
        if (type != null && !type.isEmpty()) {
            wrapper.eq(HelpApply::getType, type);
        }
        wrapper.orderByDesc(HelpApply::getCreateTime);
        Page<HelpApply> result = helpApplyService.page(pageParam, wrapper);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<HelpApply> getById(@PathVariable Long id) {
        HelpApply helpApply = helpApplyService.getById(id);
        return Result.success(helpApply);
    }

    @PutMapping
    public Result<Void> update(@RequestBody HelpApply helpApply) {
        helpApplyService.updateById(helpApply);
        return Result.success();
    }

    @PostMapping("/audit")
    public Result<Void> audit(@RequestBody HelpApply helpApply) {
        helpApply.setAuditTime(LocalDateTime.now());
        helpApplyService.updateById(helpApply);
        return Result.success();
    }

    @PostMapping("/help")
    public Result<Void> help(@RequestBody HelpApply helpApply) {
        helpApply.setHelpTime(LocalDateTime.now());
        helpApplyService.updateById(helpApply);
        return Result.success();
    }
}
