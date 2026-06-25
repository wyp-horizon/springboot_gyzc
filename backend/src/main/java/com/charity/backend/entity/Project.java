package com.charity.backend.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("crowd_project")
public class Project {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String title;
    private String category;
    private String coverImage;
    private String images;
    private String description;
    private BigDecimal targetAmount;
    private BigDecimal currentAmount;
    private Integer donorCount;
    private Integer days;
    private LocalDateTime endTime;
    private String beneficiaryName;
    private String beneficiaryRelation;
    private String province;
    private String city;
    private String district;
    private String address;
    private String medicalCertificate;
    private String povertyCertificate;
    private String idCardFront;
    private String idCardBack;
    private String otherMaterials;
    private String status;
    private String auditOpinion;
    private LocalDateTime auditTime;
    private Long auditorId;
    private Integer isRecommend;
    private Integer isUrgent;
    private Integer viewCount;
    private Integer shareCount;
    private Integer likeCount;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    @TableLogic
    private Integer deleted;
}
