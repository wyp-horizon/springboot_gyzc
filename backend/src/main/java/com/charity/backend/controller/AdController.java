package com.charity.backend.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.charity.backend.common.Result;
import com.charity.backend.entity.Ad;
import com.charity.backend.service.AdService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ad")
public class AdController {

    @Autowired
    private AdService adService;

    @GetMapping("/list")
    public Result<Page<Ad>> list(@RequestParam(defaultValue = "1") Integer page,
                                   @RequestParam(defaultValue = "10") Integer pageSize,
                                   @RequestParam(required = false) String platform) {
        Page<Ad> pageParam = new Page<>(page, pageSize);
        LambdaQueryWrapper<Ad> wrapper = new LambdaQueryWrapper<>();
        if (platform != null) {
            wrapper.eq(Ad::getPlatform, platform);
        }
        wrapper.orderByAsc(Ad::getSort);
        Page<Ad> result = adService.page(pageParam, wrapper);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<Ad> getById(@PathVariable Long id) {
        Ad ad = adService.getById(id);
        return Result.success(ad);
    }

    @PostMapping
    public Result<Void> save(@RequestBody Ad ad) {
        adService.save(ad);
        return Result.success();
    }

    @PutMapping
    public Result<Void> update(@RequestBody Ad ad) {
        adService.updateById(ad);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        adService.removeById(id);
        return Result.success();
    }

    @GetMapping("/enabled")
    public Result<List<Ad>> getEnabled(@RequestParam(defaultValue = "pc") String platform) {
        LambdaQueryWrapper<Ad> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Ad::getStatus, 1);
        wrapper.eq(Ad::getPlatform, platform);
        wrapper.orderByAsc(Ad::getSort);
        List<Ad> list = adService.list(wrapper);
        return Result.success(list);
    }
}
