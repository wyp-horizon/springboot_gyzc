package com.charity.backend.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.charity.backend.entity.DonateItem;
import com.charity.backend.mapper.DonateItemMapper;
import com.charity.backend.service.DonateItemService;
import org.springframework.stereotype.Service;

@Service
public class DonateItemServiceImpl extends ServiceImpl<DonateItemMapper, DonateItem> implements DonateItemService {
}
