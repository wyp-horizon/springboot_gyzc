package com.charity.backend.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.charity.backend.common.Result;
import com.charity.backend.entity.Withdraw;
import com.charity.backend.service.WithdrawService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/withdraw")
public class WithdrawController {

    @Autowired
    private WithdrawService withdrawService;

    @GetMapping("/list")
    public Result<Page<Withdraw>> list(@RequestParam(defaultValue = "1") Integer page,
                                        @RequestParam(defaultValue = "10") Integer pageSize,
                                        @RequestParam(required = false) String status) {
        Page<Withdraw> pageParam = new Page<>(page, pageSize);
        LambdaQueryWrapper<Withdraw> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(Withdraw::getStatus, status);
        }
        wrapper.orderByDesc(Withdraw::getCreateTime);
        Page<Withdraw> result = withdrawService.page(pageParam, wrapper);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<Withdraw> getById(@PathVariable Long id) {
        Withdraw withdraw = withdrawService.getById(id);
        return Result.success(withdraw);
    }

    @PutMapping
    public Result<Void> update(@RequestBody Withdraw withdraw) {
        withdrawService.updateById(withdraw);
        return Result.success();
    }

    @PostMapping("/audit")
    public Result<Void> audit(@RequestBody Withdraw withdraw) {
        withdraw.setAuditTime(LocalDateTime.now());
        withdrawService.updateById(withdraw);
        return Result.success();
    }

    @PostMapping("/pay")
    public Result<Void> pay(@RequestBody Withdraw withdraw) {
        withdraw.setPayTime(LocalDateTime.now());
        withdraw.setStatus("paid");
        withdrawService.updateById(withdraw);
        return Result.success();
    }
}
