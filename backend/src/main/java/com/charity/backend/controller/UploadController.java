package com.charity.backend.controller;

import com.charity.backend.common.Result;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/upload")
@CrossOrigin
public class UploadController {

    @Value("${upload.path:./uploads}")
    private String uploadPath;

    @Value("${upload.url:http://localhost:8080/uploads}")
    private String uploadUrl;

    @PostMapping("/image")
    public Result<Map<String, String>> uploadImage(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return Result.error("请选择文件");
        }

        try {
            // 获取文件扩展名
            String originalFilename = file.getOriginalFilename();
            String extension = originalFilename != null ? originalFilename.substring(originalFilename.lastIndexOf(".")) : ".jpg";
            
            // 生成新的文件名
            String newFileName = UUID.randomUUID().toString().replace("-", "") + extension;
            
            // 按日期创建目录
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy/MM/dd");
            String datePath = sdf.format(new Date());
            
            // 获取绝对路径，先获取当前工作目录
            File baseDir = new File(System.getProperty("user.dir"));
            File uploadDir = new File(baseDir, uploadPath);
            
            // 创建完整的目标目录
            File targetDir = new File(uploadDir, datePath);
            if (!targetDir.exists()) {
                boolean created = targetDir.mkdirs();
                System.out.println("目录创建: " + targetDir.getAbsolutePath() + ", 结果: " + created);
            }
            
            // 保存文件
            File destFile = new File(targetDir, newFileName);
            System.out.println("保存文件到: " + destFile.getAbsolutePath());
            file.transferTo(destFile);
            
            // 返回文件URL
            String fileUrl = uploadUrl + "/" + datePath.replace("\\", "/") + "/" + newFileName;
            
            Map<String, String> result = new HashMap<>();
            result.put("url", fileUrl);
            result.put("name", newFileName);
            
            System.out.println("文件上传成功，URL: " + fileUrl);
            return Result.success(result);
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("上传失败: " + e.getMessage());
            return Result.error("文件上传失败：" + e.getMessage());
        }
    }
}
