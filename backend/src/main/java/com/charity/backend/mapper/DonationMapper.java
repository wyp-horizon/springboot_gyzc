package com.charity.backend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.charity.backend.entity.Donation;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface DonationMapper extends BaseMapper<Donation> {
}
