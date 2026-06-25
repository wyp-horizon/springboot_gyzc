package com.charity.backend.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.charity.backend.common.Result;
import com.charity.backend.entity.Config;
import com.charity.backend.service.ConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/config")
public class ConfigController {

    @Autowired
    private ConfigService configService;

    @GetMapping("/list")
    public Result<Page<Config>> list(@RequestParam(defaultValue = "1") Integer page,
                                       @RequestParam(defaultValue = "10") Integer pageSize,
                                       @RequestParam(required = false) String groupName) {
        Page<Config> pageParam = new Page<>(page, pageSize);
        LambdaQueryWrapper<Config> wrapper = new LambdaQueryWrapper<>();
        if (groupName != null) {
            wrapper.eq(Config::getGroupName, groupName);
        }
        wrapper.orderByAsc(Config::getSort);
        Page<Config> result = configService.page(pageParam, wrapper);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<Config> getById(@PathVariable Long id) {
        Config config = configService.getById(id);
        return Result.success(config);
    }

    @GetMapping("/key/{key}")
    public Result<Config> getByKey(@PathVariable String key) {
        LambdaQueryWrapper<Config> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Config::getConfigKey, key);
        Config config = configService.getOne(wrapper);
        return Result.success(config);
    }

    @PostMapping
    public Result<Void> save(@RequestBody Config config) {
        configService.save(config);
        return Result.success();
    }

    @PutMapping
    public Result<Void> update(@RequestBody Config config) {
        configService.updateById(config);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        configService.removeById(id);
        return Result.success();
    }

    @GetMapping("/group/{groupName}")
    public Result<List<Config>> getByGroup(@PathVariable String groupName) {
        LambdaQueryWrapper<Config> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Config::getGroupName, groupName);
        wrapper.orderByAsc(Config::getSort);
        List<Config> list = configService.list(wrapper);
        return Result.success(list);
    }
}
