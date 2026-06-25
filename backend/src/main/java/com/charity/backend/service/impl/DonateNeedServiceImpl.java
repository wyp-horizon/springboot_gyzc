package com.charity.backend.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.charity.backend.entity.DonateNeed;
import com.charity.backend.mapper.DonateNeedMapper;
import com.charity.backend.service.DonateNeedService;
import org.springframework.stereotype.Service;

@Service
public class DonateNeedServiceImpl extends ServiceImpl<DonateNeedMapper, DonateNeed> implements DonateNeedService {
}
