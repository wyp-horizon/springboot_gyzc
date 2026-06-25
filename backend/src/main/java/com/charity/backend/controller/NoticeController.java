package com.charity.backend.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.charity.backend.common.Result;
import com.charity.backend.entity.Notice;
import com.charity.backend.service.NoticeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notice")
public class NoticeController {

    @Autowired
    private NoticeService noticeService;

    @GetMapping("/list")
    public Result<Page<Notice>> list(@RequestParam(defaultValue = "1") Integer page,
                                       @RequestParam(defaultValue = "10") Integer pageSize,
                                       @RequestParam(required = false) String type) {
        Page<Notice> pageParam = new Page<>(page, pageSize);
        LambdaQueryWrapper<Notice> wrapper = new LambdaQueryWrapper<>();
        if (type != null) {
            wrapper.eq(Notice::getType, type);
        }
        wrapper.eq(Notice::getStatus, 1);
        wrapper.orderByDesc(Notice::getIsTop);
        wrapper.orderByDesc(Notice::getPublishTime);
        Page<Notice> result = noticeService.page(pageParam, wrapper);
        return Result.success(result);
    }

    @GetMapping("/enabled")
    public Result<List<Notice>> getEnabled(@RequestParam(required = false) String type) {
        LambdaQueryWrapper<Notice> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Notice::getStatus, 1);
        if (type != null) {
            wrapper.eq(Notice::getType, type);
        }
        wrapper.orderByDesc(Notice::getIsTop);
        wrapper.orderByDesc(Notice::getPublishTime);
        wrapper.last("LIMIT 10");
        List<Notice> list = noticeService.list(wrapper);
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result<Notice> getById(@PathVariable Long id) {
        Notice notice = noticeService.getById(id);
        return Result.success(notice);
    }

    @PostMapping
    public Result<Void> save(@RequestBody Notice notice) {
        noticeService.save(notice);
        return Result.success();
    }

    @PutMapping
    public Result<Void> update(@RequestBody Notice notice) {
        noticeService.updateById(notice);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        noticeService.removeById(id);
        return Result.success();
    }
}
