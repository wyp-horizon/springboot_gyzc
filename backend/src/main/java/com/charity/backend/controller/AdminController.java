package com.charity.backend.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.charity.backend.common.Result;
import com.charity.backend.entity.Admin;
import com.charity.backend.service.AdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private AdminService adminService;

    private BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    // admin123的BCrypt加密值
    private static final String DEFAULT_PASSWORD_HASH = "$2a$10$D9zQmBd6rJtHq0fG6yWf7eCz6uQ8rT8uQ8rT8uQ8rT8uQ8rT8uQ8u";

    @GetMapping("/list")
    public Result<Page<Admin>> list(@RequestParam(defaultValue = "1") Integer page,
                                      @RequestParam(defaultValue = "10") Integer pageSize,
                                      @RequestParam(required = false) String username) {
        Page<Admin> pageParam = new Page<>(page, pageSize);
        LambdaQueryWrapper<Admin> wrapper = new LambdaQueryWrapper<>();
        if (username != null) {
            wrapper.like(Admin::getUsername, username);
        }
        wrapper.orderByDesc(Admin::getCreateTime);
        Page<Admin> result = adminService.page(pageParam, wrapper);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<Admin> getById(@PathVariable Long id) {
        Admin admin = adminService.getById(id);
        return Result.success(admin);
    }

    @PostMapping
    public Result<Void> save(@RequestBody Admin admin) {
        // 设置默认密码 admin123 (BCrypt加密)
        admin.setPassword(passwordEncoder.encode("admin123"));
        adminService.save(admin);
        return Result.success();
    }

    @PutMapping
    public Result<Void> update(@RequestBody Admin admin) {
        adminService.updateById(admin);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        adminService.removeById(id);
        return Result.success();
    }

    @PutMapping("/reset-password/{id}")
    public Result<Void> resetPassword(@PathVariable Long id) {
        Admin admin = adminService.getById(id);
        if (admin != null) {
            admin.setPassword(passwordEncoder.encode("admin123"));
            adminService.updateById(admin);
        }
        return Result.success();
    }

    @PutMapping("/change-password")
    public Result<Void> changePassword(@RequestBody Map<String, Object> params) {
        Long id = Long.valueOf(params.get("id").toString());
        String oldPassword = params.get("oldPassword").toString();
        String newPassword = params.get("newPassword").toString();
        
        Admin admin = adminService.getById(id);
        if (admin == null) {
            return Result.error("管理员不存在");
        }
        
        if (!passwordEncoder.matches(oldPassword, admin.getPassword())) {
            return Result.error("原密码错误");
        }
        
        admin.setPassword(passwordEncoder.encode(newPassword));
        adminService.updateById(admin);
        return Result.success();
    }

    /**
     * 临时接口：初始化admin密码为admin123（BCrypt加密）
     */
    @PostMapping("/init-admin-password")
    public Result<String> initAdminPassword() {
        LambdaQueryWrapper<Admin> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Admin::getUsername, "admin");
        Admin admin = adminService.getOne(wrapper);
        
        if (admin == null) {
            return Result.error("admin用户不存在");
        }
        
        admin.setPassword(passwordEncoder.encode("admin123"));
        if (admin.getRoleType() == null) {
            admin.setRoleType(1);
        }
        adminService.updateById(admin);
        
        return Result.success("admin密码已初始化为: admin123");
    }
}
