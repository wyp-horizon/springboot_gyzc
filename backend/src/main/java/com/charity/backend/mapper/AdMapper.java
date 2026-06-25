package com.charity.backend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.charity.backend.entity.Ad;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface AdMapper extends BaseMapper<Ad> {
}
