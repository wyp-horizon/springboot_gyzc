package com.charity.backend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.charity.backend.entity.Notice;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface NoticeMapper extends BaseMapper<Notice> {
}
