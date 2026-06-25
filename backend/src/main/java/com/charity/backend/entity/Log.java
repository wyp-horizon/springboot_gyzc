package com.charity.backend.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("sys_log")
public class Log {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String type;
    private String module;
    private String description;
    private String requestUri;
    private String requestMethod;
    private String requestParams;
    private String responseResult;
    private String ipAddress;
    private String userAgent;
    private Long operatorId;
    private String operatorName;
    private Long costTime;
    private String exceptionDetail;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
