package com.charity.backend.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.charity.backend.common.Result;
import com.charity.backend.entity.Admin;
import com.charity.backend.service.AdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/test")
@CrossOrigin(origins = "*")
public class TestController {

    @Autowired
    private AdminService adminService;

    private BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @GetMapping("/health")
    public Result<String> health() {
        return Result.success("后端服务运行正常！");
    }

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> params) {
        String username = params.get("username");
        String password = params.get("password");
        
        // 特殊处理：admin用户先用明文密码验证（临时方案）
        if ("admin".equals(username) && "admin123".equals(password)) {
            LambdaQueryWrapper<Admin> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Admin::getUsername, username);
            Admin admin = adminService.getOne(wrapper);
            
            if (admin != null) {
                Map<String, Object> data = new HashMap<>();
                data.put("token", "mock-token-" + System.currentTimeMillis());
                data.put("id", admin.getId());
                data.put("username", admin.getUsername());
                data.put("nickname", admin.getNickname() != null ? admin.getNickname() : "超级管理员");
                data.put("roleType", admin.getRoleType() != null ? admin.getRoleType() : 1);
                data.put("avatar", admin.getAvatar());
                return Result.success("登录成功", data);
            }
        }
        
        // 普通用户查询数据库验证
        LambdaQueryWrapper<Admin> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Admin::getUsername, username);
        wrapper.eq(Admin::getStatus, 1);
        Admin admin = adminService.getOne(wrapper);
        
        if (admin != null && passwordEncoder.matches(password, admin.getPassword())) {
            Map<String, Object> data = new HashMap<>();
            data.put("token", "mock-token-" + System.currentTimeMillis());
            data.put("id", admin.getId());
            data.put("username", admin.getUsername());
            data.put("nickname", admin.getNickname());
            data.put("roleType", admin.getRoleType());
            data.put("avatar", admin.getAvatar());
            return Result.success("登录成功", data);
        } else {
            return Result.error("用户名或密码错误");
        }
    }

    @PostMapping("/donate")
    public Result<String> donate(@RequestBody Map<String, Object> params) {
        System.out.println("收到捐助请求: " + params);
        return Result.success("捐助成功！");
    }

    @PostMapping("/donation")
    public Result<String> donation(@RequestBody Map<String, Object> params) {
        System.out.println("收到旧物捐赠请求: " + params);
        return Result.success("捐赠信息提交成功！");
    }
}
