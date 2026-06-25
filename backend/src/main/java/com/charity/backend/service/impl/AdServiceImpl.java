package com.charity.backend.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.charity.backend.entity.Ad;
import com.charity.backend.mapper.AdMapper;
import com.charity.backend.service.AdService;
import org.springframework.stereotype.Service;

@Service
public class AdServiceImpl extends ServiceImpl<AdMapper, Ad> implements AdService {
}
