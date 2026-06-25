package com.charity.backend.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.charity.backend.entity.HelpApply;
import com.charity.backend.mapper.HelpApplyMapper;
import com.charity.backend.service.HelpApplyService;
import org.springframework.stereotype.Service;

@Service
public class HelpApplyServiceImpl extends ServiceImpl<HelpApplyMapper, HelpApply> implements HelpApplyService {
}
