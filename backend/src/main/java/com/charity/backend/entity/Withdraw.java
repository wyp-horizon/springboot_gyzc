package com.charity.backend.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("crowd_withdraw")
public class Withdraw {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long projectId;
    private Long userId;
    private String orderNo;
    private BigDecimal amount;
    private BigDecimal fee;
    private BigDecimal actualAmount;
    private String bankName;
    private String bankAccount;
    private String accountName;
    private String reason;
    private String usageImages;
    private String usageDescription;
    private String status;
    private String auditOpinion;
    private LocalDateTime auditTime;
    private Long auditorId;
    private LocalDateTime payTime;
    private String payVoucher;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    @TableLogic
    private Integer deleted;
}
