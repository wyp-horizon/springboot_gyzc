package com.charity.backend.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.charity.backend.common.Result;
import com.charity.backend.entity.Log;
import com.charity.backend.service.LogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/log")
public class LogController {

    @Autowired
    private LogService logService;

    @GetMapping("/list")
    public Result<Page<Log>> list(@RequestParam(defaultValue = "1") Integer page,
                                    @RequestParam(defaultValue = "10") Integer pageSize,
                                    @RequestParam(required = false) String type,
                                    @RequestParam(required = false) String module) {
        Page<Log> pageParam = new Page<>(page, pageSize);
        LambdaQueryWrapper<Log> wrapper = new LambdaQueryWrapper<>();
        if (type != null) {
            wrapper.eq(Log::getType, type);
        }
        if (module != null) {
            wrapper.eq(Log::getModule, module);
        }
        wrapper.orderByDesc(Log::getCreateTime);
        Page<Log> result = logService.page(pageParam, wrapper);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<Log> getById(@PathVariable Long id) {
        Log log = logService.getById(id);
        return Result.success(log);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        logService.removeById(id);
        return Result.success();
    }

    @DeleteMapping("/clear")
    public Result<Void> clear() {
        logService.remove(null);
        return Result.success();
    }
}
