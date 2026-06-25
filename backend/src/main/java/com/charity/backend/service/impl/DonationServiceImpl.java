package com.charity.backend.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.charity.backend.entity.Donation;
import com.charity.backend.mapper.DonationMapper;
import com.charity.backend.service.DonationService;
import org.springframework.stereotype.Service;

@Service
public class DonationServiceImpl extends ServiceImpl<DonationMapper, Donation> implements DonationService {
}
