package com.charity.backend.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("help_apply")
public class HelpApply {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String type;
    private String title;
    private String name;
    private String gender;
    private Integer age;
    private String phone;
    private String province;
    private String city;
    private String district;
    private String address;
    private String familySituation;
    private String helpReason;
    private String helpContent;
    private String images;
    private String materials;
    private String status;
    private String auditOpinion;
    private LocalDateTime auditTime;
    private Long auditorId;
    private Long volunteerId;
    private BigDecimal helpAmount;
    private String helpMaterials;
    private LocalDateTime helpTime;
    private String helpDescription;
    private String feedbackImages;
    private String feedbackContent;
    private Integer isPublic;
    private Integer viewCount;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    @TableLogic
    private Integer deleted;
}
