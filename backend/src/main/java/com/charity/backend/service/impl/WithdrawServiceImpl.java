package com.charity.backend.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.charity.backend.entity.Withdraw;
import com.charity.backend.mapper.WithdrawMapper;
import com.charity.backend.service.WithdrawService;
import org.springframework.stereotype.Service;

@Service
public class WithdrawServiceImpl extends ServiceImpl<WithdrawMapper, Withdraw> implements WithdrawService {
}
