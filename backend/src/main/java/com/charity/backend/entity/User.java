package com.charity.backend.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("sys_user")
public class User {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String username;
    private String password;
    private String nickname;
    private String avatar;
    private String phone;
    private String email;
    private String realName;
    private String idCard;
    private Integer isVerified;
    private String idCardFront;
    private String idCardBack;
    private String verifyStatus;
    private String verifyOpinion;
    private LocalDateTime verifyTime;
    private Long verifyUserId;
    private Integer userType;
    private Integer status;
    private Integer loveValue;
    private Integer level;
    private String openid;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    @TableLogic
    private Integer deleted;
}
