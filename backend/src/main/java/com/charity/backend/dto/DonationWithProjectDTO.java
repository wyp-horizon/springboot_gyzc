package com.charity.backend.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class DonationWithProjectDTO {
    private Long id;
    private Long projectId;
    private String projectName;
    private Long userId;
    private String orderNo;
    private BigDecimal amount;
    private String message;
    private Integer isAnonymous;
    private String donorName;
    private String payType;
    private String payStatus;
    private LocalDateTime payTime;
    private LocalDateTime createTime;
}
