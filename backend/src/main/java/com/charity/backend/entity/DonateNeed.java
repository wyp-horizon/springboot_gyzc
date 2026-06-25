package com.charity.backend.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("donate_need")
public class DonateNeed {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String title;
    private String category;
    private String coverImage;
    private String description;
    private String items;
    private Integer totalQuantity;
    private Integer receivedQuantity;
    private String season;
    private String targetPeople;
    private String province;
    private String city;
    private String district;
    private String address;
    private String schoolName;
    private String contactName;
    private String contactPhone;
    private String status;
    private Integer isRecommend;
    private Integer viewCount;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    @TableLogic
    private Integer deleted;
}
