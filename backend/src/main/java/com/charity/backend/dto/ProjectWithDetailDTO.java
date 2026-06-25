package com.charity.backend.dto;

import com.charity.backend.entity.Donation;
import com.charity.backend.entity.Project;
import com.charity.backend.entity.User;
import lombok.Data;

import java.util.List;

@Data
public class ProjectWithDetailDTO extends Project {
    private String sponsorName; // 发起人姓名
    private String sponsorAvatar; // 发起人头像
    private Integer remainingDays; // 剩余天数
    private List<Donation> latestDonations; // 最新捐助列表
}
