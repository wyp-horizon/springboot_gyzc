package com.charity.backend.controller;

import cn.hutool.core.codec.Base64;
import cn.hutool.core.img.ImgUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.charity.backend.common.Result;
import com.charity.backend.dto.DonationWithProjectDTO;
import com.charity.backend.dto.ProjectWithDetailDTO;
import com.charity.backend.entity.Donation;
import com.charity.backend.entity.DonateItem;
import com.charity.backend.entity.Project;
import com.charity.backend.entity.User;
import com.charity.backend.service.DonationService;
import com.charity.backend.service.DonateItemService;
import com.charity.backend.service.ProjectService;
import com.charity.backend.service.UserService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.DigestUtils;
import org.springframework.web.bind.annotation.*;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;
    
    @Autowired
    private DonationService donationService;
    
    @Autowired
    private ProjectService projectService;
    
    @Autowired
    private DonateItemService donateItemService;

    @PostMapping("/register")
    public Result<Map<String, Object>> register(@RequestBody Map<String, String> params) {
        String username = params.get("username");
        String password = params.get("password");
        String confirmPassword = params.get("confirmPassword");
        String phone = params.get("phone");
        String email = params.get("email");
        String captcha = params.get("captcha");
        String captchaKey = params.get("captchaKey");

        if (username == null || username.trim().isEmpty()) {
            return Result.error("用户名不能为空");
        }
        if (password == null || password.length() < 6) {
            return Result.error("密码长度不能少于6位");
        }
        if (!password.equals(confirmPassword)) {
            return Result.error("两次输入的密码不一致");
        }

        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, username);
        User existUser = userService.getOne(wrapper);
        if (existUser != null) {
            return Result.error("用户名已存在");
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(DigestUtils.md5DigestAsHex(password.getBytes()));
        user.setNickname(username);
        user.setPhone(phone);
        user.setEmail(email);
        user.setUserType(1);
        user.setStatus(1);
        user.setIsVerified(0);
        user.setLoveValue(0);
        user.setLevel(1);

        userService.save(user);

        String token = UUID.randomUUID().toString().replace("-", "");
        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("id", user.getId());
        data.put("username", user.getUsername());
        data.put("nickname", user.getNickname());

        return Result.success("注册成功", data);
    }

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> params) {
        String username = params.get("username");
        String password = params.get("password");

        if (username == null || username.trim().isEmpty()) {
            return Result.error("用户名不能为空");
        }
        if (password == null || password.trim().isEmpty()) {
            return Result.error("密码不能为空");
        }

        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, username);
        User user = userService.getOne(wrapper);

        if (user == null) {
            return Result.error("用户不存在");
        }

        String md5Password = DigestUtils.md5DigestAsHex(password.getBytes());
        if (!md5Password.equals(user.getPassword())) {
            return Result.error("密码错误");
        }

        if (user.getStatus() != 1) {
            return Result.error("账号已被禁用");
        }

        String token = UUID.randomUUID().toString().replace("-", "");
        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("id", user.getId());
        data.put("username", user.getUsername());
        data.put("nickname", user.getNickname());
        data.put("avatar", user.getAvatar());
        data.put("phone", user.getPhone());
        data.put("email", user.getEmail());
        data.put("isVerified", user.getIsVerified());
        data.put("loveValue", user.getLoveValue());
        data.put("level", user.getLevel());

        return Result.success("登录成功", data);
    }

    @GetMapping("/list")
    public Result<Page<User>> list(@RequestParam(defaultValue = "1") Integer page,
                                    @RequestParam(defaultValue = "10") Integer pageSize,
                                    @RequestParam(required = false) String keyword) {
        Page<User> pageParam = new Page<>(page, pageSize);
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null) {
            wrapper.and(w -> w.like(User::getUsername, keyword)
                    .or().like(User::getPhone, keyword)
                    .or().like(User::getNickname, keyword));
        }
        wrapper.orderByDesc(User::getCreateTime);
        Page<User> result = userService.page(pageParam, wrapper);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<User> getById(@PathVariable Long id) {
        User user = userService.getById(id);
        return Result.success(user);
    }

    @PostMapping
    public Result<Void> save(@RequestBody User user) {
        userService.save(user);
        return Result.success();
    }

    @PutMapping
    public Result<Void> update(@RequestBody User user) {
        userService.updateById(user);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        userService.removeById(id);
        return Result.success();
    }

    @GetMapping("/info")
    public Result<Map<String, Object>> getUserInfo(@RequestHeader(value = "Authorization", required = false) String authHeader) {
        Long userId = 1L;
        if (authHeader != null && authHeader.contains("user-")) {
            try {
                userId = Long.parseLong(authHeader.replace("user-", ""));
            } catch (Exception e) {
                userId = 1L;
            }
        }
        User user = userService.getById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }
        Map<String, Object> data = new HashMap<>();
        data.put("id", user.getId());
        data.put("username", user.getUsername());
        data.put("nickname", user.getNickname());
        data.put("avatar", user.getAvatar());
        data.put("phone", user.getPhone());
        data.put("email", user.getEmail());
        data.put("isVerified", user.getIsVerified());
        data.put("verifyStatus", user.getVerifyStatus());
        data.put("loveValue", user.getLoveValue());
        data.put("level", user.getLevel());
        
        LambdaQueryWrapper<Donation> donateWrapper = new LambdaQueryWrapper<>();
        donateWrapper.eq(Donation::getUserId, user.getId());
        donateWrapper.eq(Donation::getPayStatus, "paid");
        List<Donation> donations = donationService.list(donateWrapper);
        BigDecimal totalDonate = BigDecimal.ZERO;
        for (Donation d : donations) {
            if (d.getAmount() != null) {
                totalDonate = totalDonate.add(d.getAmount());
            }
        }
        data.put("totalDonate", totalDonate);
        data.put("donateCount", donations.size());
        
        return Result.success(data);
    }

    @GetMapping("/donations")
    public Result<List<DonationWithProjectDTO>> getUserDonations(@RequestHeader(value = "Authorization", required = false) String authHeader) {
        Long userId = 1L;
        if (authHeader != null && authHeader.contains("user-")) {
            try {
                userId = Long.parseLong(authHeader.replace("user-", ""));
            } catch (Exception e) {
                userId = 1L;
            }
        }
        LambdaQueryWrapper<Donation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Donation::getUserId, userId);
        wrapper.orderByDesc(Donation::getCreateTime);
        List<Donation> list = donationService.list(wrapper);
        
        List<DonationWithProjectDTO> result = new ArrayList<>();
        for (Donation donation : list) {
            DonationWithProjectDTO dto = new DonationWithProjectDTO();
            BeanUtils.copyProperties(donation, dto);
            
            if (donation.getProjectId() != null) {
                Project project = projectService.getById(donation.getProjectId());
                if (project != null) {
                    dto.setProjectName(project.getTitle());
                } else {
                    dto.setProjectName("未知项目");
                }
            } else {
                dto.setProjectName("未知项目");
            }
            
            result.add(dto);
        }
        
        return Result.success(result);
    }
    
    @GetMapping("/item-donations")
    public Result<List<DonateItem>> getUserItemDonations(@RequestHeader(value = "Authorization", required = false) String authHeader) {
        Long userId = 1L;
        if (authHeader != null && authHeader.contains("user-")) {
            try {
                userId = Long.parseLong(authHeader.replace("user-", ""));
            } catch (Exception e) {
                userId = 1L;
            }
        }
        System.out.println("获取用户捐赠列表，userId: " + userId);
        LambdaQueryWrapper<DonateItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DonateItem::getUserId, userId);
        wrapper.orderByDesc(DonateItem::getCreateTime);
        List<DonateItem> list = donateItemService.list(wrapper);
        System.out.println("捐赠列表数量: " + list.size());
        for (DonateItem item : list) {
            System.out.println("Item [" + item.getId() + "] category=" + item.getTitle() + ", category=" + item.getCategory() + ", condition=" + item.getCondition());
        }
        return Result.success(list);
    }

    @PostMapping("/avatar")
    public Result<Void> updateAvatar(@RequestHeader(value = "Authorization", required = false) String authHeader,
                                      @RequestBody Map<String, String> params) {
        Long userId = 1L;
        if (authHeader != null && authHeader.contains("user-")) {
            try {
                userId = Long.parseLong(authHeader.replace("user-", ""));
            } catch (Exception e) {
                userId = 1L;
            }
        }
        User user = userService.getById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }
        String avatar = params.get("avatar");
        if (avatar != null) {
            String compressedAvatar = compressAvatar(avatar);
            user.setAvatar(compressedAvatar);
            userService.updateById(user);
        }
        return Result.success();
    }
    
    private String compressAvatar(String base64Image) {
        try {
            if (base64Image == null || base64Image.isEmpty()) {
                return base64Image;
            }
            
            String base64Data = base64Image;
            if (base64Image.contains(",")) {
                String[] parts = base64Image.split(",", 2);
                base64Data = parts[1];
            }
            
            byte[] imageBytes = Base64.decode(base64Data);
            BufferedImage image = ImgUtil.read(new ByteArrayInputStream(imageBytes));
            
            if (image == null) {
                return base64Image;
            }
            
            int width = image.getWidth();
            int height = image.getHeight();
            int maxSize = 300;
            
            if (width > maxSize || height > maxSize) {
                double ratio = Math.min((double) maxSize / width, (double) maxSize / height);
                int newWidth = (int) (width * ratio);
                int newHeight = (int) (height * ratio);
                image = (BufferedImage) ImgUtil.scale(image, newWidth, newHeight);
            }
            
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            ImgUtil.writeJpg(image, outputStream);
            byte[] compressedBytes = outputStream.toByteArray();
            
            String compressedBase64 = Base64.encode(compressedBytes);
            return "data:image/jpeg;base64," + compressedBase64;
            
        } catch (Exception e) {
            return base64Image;
        }
    }

    @GetMapping("/verify/list")
    public Result<Page<User>> getVerifyList(@RequestParam(defaultValue = "1") Integer page,
                                              @RequestParam(defaultValue = "10") Integer pageSize,
                                              @RequestParam(required = false) String status) {
        Page<User> pageParam = new Page<>(page, pageSize);
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.isNotNull(User::getRealName);
        wrapper.isNotNull(User::getIdCard);
        if (status != null && !status.isEmpty()) {
            wrapper.eq(User::getVerifyStatus, status);
        } else {
            wrapper.in(User::getVerifyStatus, "pending", "approved", "rejected");
        }
        wrapper.orderByDesc(User::getCreateTime);
        Page<User> result = userService.page(pageParam, wrapper);
        return Result.success(result);
    }

    @PostMapping("/verify/approve/{id}")
    public Result<Void> approveVerify(@PathVariable Long id) {
        User user = userService.getById(id);
        if (user == null) {
            return Result.error("用户不存在");
        }
        user.setVerifyStatus("approved");
        user.setIsVerified(1);
        user.setVerifyTime(LocalDateTime.now());
        user.setVerifyUserId(1L);
        userService.updateById(user);
        return Result.success();
    }

    @PostMapping("/verify/reject/{id}")
    public Result<Void> rejectVerify(@PathVariable Long id, @RequestBody Map<String, String> params) {
        User user = userService.getById(id);
        if (user == null) {
            return Result.error("用户不存在");
        }
        String opinion = params.get("opinion");
        user.setVerifyStatus("rejected");
        user.setIsVerified(0);
        user.setVerifyOpinion(opinion);
        user.setVerifyTime(LocalDateTime.now());
        user.setVerifyUserId(1L);
        userService.updateById(user);
        return Result.success();
    }

    @PostMapping("/verify/reset/{id}")
    public Result<Void> resetVerify(@PathVariable Long id) {
        User user = userService.getById(id);
        if (user == null) {
            return Result.error("用户不存在");
        }
        user.setVerifyStatus("pending");
        user.setIsVerified(0);
        user.setVerifyOpinion(null);
        user.setVerifyTime(null);
        user.setVerifyUserId(null);
        userService.updateById(user);
        return Result.success();
    }

    @PostMapping("/verify")
    public Result<String> submitVerify(@RequestHeader(value = "Authorization", required = false) String authHeader, @RequestBody Map<String, Object> params) {
        Long userId = 1L;
        if (authHeader != null && authHeader.contains("user-")) {
            try {
                userId = Long.parseLong(authHeader.replace("user-", ""));
            } catch (Exception e) {
                userId = 1L;
            }
        }
        User user = userService.getById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }
        
        String realName = (String) params.get("realName");
        String idCard = (String) params.get("idCard");
        String idCardFront = (String) params.get("idCardFront");
        String idCardBack = (String) params.get("idCardBack");
        
        if (realName == null || realName.trim().isEmpty()) {
            return Result.error("真实姓名不能为空");
        }
        if (idCard == null || idCard.trim().isEmpty()) {
            return Result.error("身份证号不能为空");
        }
        if (idCardFront == null || idCardFront.trim().isEmpty()) {
            return Result.error("身份证正面照片不能为空");
        }
        if (idCardBack == null || idCardBack.trim().isEmpty()) {
            return Result.error("身份证反面照片不能为空");
        }
        
        user.setRealName(realName);
        user.setIdCard(idCard);
        user.setIdCardFront(idCardFront);
        user.setIdCardBack(idCardBack);
        user.setVerifyStatus("pending");
        user.setIsVerified(0);
        
        userService.updateById(user);
        return Result.success("认证信息提交成功，等待审核");
    }
    
    @PostMapping("/change-password")
    public Result<Void> changePassword(@RequestHeader(value = "Authorization", required = false) String authHeader, @RequestBody Map<String, String> params) {
        Long userId = 1L;
        if (authHeader != null && authHeader.contains("user-")) {
            try {
                userId = Long.parseLong(authHeader.replace("user-", ""));
            } catch (Exception e) {
                userId = 1L;
            }
        }
        User user = userService.getById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }
        
        String oldPassword = params.get("oldPassword");
        String newPassword = params.get("newPassword");
        String confirmPassword = params.get("confirmPassword");
        
        if (oldPassword == null || oldPassword.trim().isEmpty()) {
            return Result.error("原密码不能为空");
        }
        if (newPassword == null || newPassword.length() < 6) {
            return Result.error("新密码长度不能少于6位");
        }
        if (confirmPassword == null || confirmPassword.trim().isEmpty()) {
            return Result.error("确认密码不能为空");
        }
        if (!newPassword.equals(confirmPassword)) {
            return Result.error("两次输入的密码不一致");
        }
        
        // 验证原密码
        String md5OldPassword = DigestUtils.md5DigestAsHex(oldPassword.getBytes());
        if (!md5OldPassword.equals(user.getPassword())) {
            return Result.error("原密码错误");
        }
        
        // 更新密码
        user.setPassword(DigestUtils.md5DigestAsHex(newPassword.getBytes()));
        userService.updateById(user);
        
        return Result.success();
    }
    
    @GetMapping("/my-projects")
    public Result<List<ProjectWithDetailDTO>> getMyProjects(@RequestHeader(value = "Authorization", required = false) String authHeader) {
        Long userId = 1L;
        if (authHeader != null && authHeader.contains("user-")) {
            try {
                userId = Long.parseLong(authHeader.replace("user-", ""));
            } catch (Exception e) {
                userId = 1L;
            }
        }
        System.out.println("获取用户项目列表，userId: " + userId);
        LambdaQueryWrapper<Project> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Project::getUserId, userId);
        wrapper.orderByDesc(Project::getCreateTime);
        List<Project> projects = projectService.list(wrapper);
        
        List<ProjectWithDetailDTO> result = new ArrayList<>();
        for (Project project : projects) {
            ProjectWithDetailDTO dto = new ProjectWithDetailDTO();
            BeanUtils.copyProperties(project, dto);
            
            // 获取发起人信息
            User sponsor = userService.getById(project.getUserId());
            if (sponsor != null) {
                dto.setSponsorName(sponsor.getNickname() != null ? sponsor.getNickname() : sponsor.getUsername());
                dto.setSponsorAvatar(sponsor.getAvatar());
            }
            
            // 计算剩余天数
            if (project.getEndTime() != null) {
                LocalDateTime now = LocalDateTime.now();
                if (now.isBefore(project.getEndTime())) {
                    dto.setRemainingDays((int) java.time.temporal.ChronoUnit.DAYS.between(now.toLocalDate(), project.getEndTime().toLocalDate()));
                } else {
                    dto.setRemainingDays(0);
                }
            } else {
                dto.setRemainingDays(0);
            }
            
            // 获取最新捐助（取最新的5条）
            LambdaQueryWrapper<Donation> donationWrapper = new LambdaQueryWrapper<>();
            donationWrapper.eq(Donation::getProjectId, project.getId());
            donationWrapper.eq(Donation::getPayStatus, "paid");
            donationWrapper.orderByDesc(Donation::getCreateTime);
            donationWrapper.last("LIMIT 5");
            List<Donation> latestDonations = donationService.list(donationWrapper);
            dto.setLatestDonations(latestDonations);
            
            result.add(dto);
        }
        
        System.out.println("项目列表数量: " + result.size());
        return Result.success(result);
    }
}
