package com.charity.backend.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("donate_item")
public class DonateItem {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String title;
    private String category;
    private String images;
    private String description;
    private Integer quantity;
    @TableField("`condition`")
    private String condition;
    private String donateType;
    private String province;
    private String city;
    private String district;
    private String address;
    private String receiverName;
    private String receiverPhone;
    private String expressCompany;
    private String expressNo;
    private String status;
    private String auditOpinion;
    private LocalDateTime auditTime;
    private Long auditorId;
    private Long needId;
    private LocalDateTime sortingTime;
    private Long sortingUserId;
    private LocalDateTime deliverTime;
    private LocalDateTime receiveTime;
    private String receiveImages;
    private String certificateNo;
    private Integer isPublic;
    private Integer viewCount;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    @TableLogic
    private Integer deleted;
}
