package com.charity.backend.controller;

import com.charity.backend.common.Result;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

@RestController
@RequestMapping("/api/captcha")
public class CaptchaController {

    private static final Map<String, String> captchaStore = new HashMap<>();

    @GetMapping("/generate")
    public Result<Map<String, String>> generate() {
        String captchaKey = UUID.randomUUID().toString().replace("-", "");
        String captchaCode = generateRandomCode(4);
        captchaStore.put(captchaKey, captchaCode.toLowerCase());

        Map<String, String> data = new HashMap<>();
        data.put("captchaKey", captchaKey);
        data.put("captchaCode", captchaCode);

        return Result.success(data);
    }

    @PostMapping("/verify")
    public Result<Boolean> verify(@RequestBody Map<String, String> params) {
        String captchaKey = params.get("captchaKey");
        String captchaCode = params.get("captchaCode");

        String storedCode = captchaStore.get(captchaKey);
        if (storedCode == null) {
            return Result.error("验证码已过期");
        }

        if (!storedCode.equalsIgnoreCase(captchaCode)) {
            return Result.error("验证码错误");
        }

        captchaStore.remove(captchaKey);
        return Result.success("验证成功", true);
    }

    private String generateRandomCode(int length) {
        String chars = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghjkmnpqrstuvwxyz23456789";
        Random random = new Random();
        StringBuilder code = new StringBuilder();
        for (int i = 0; i < length; i++) {
            code.append(chars.charAt(random.nextInt(chars.length())));
        }
        return code.toString();
    }
}
