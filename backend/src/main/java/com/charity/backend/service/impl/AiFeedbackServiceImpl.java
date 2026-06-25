package com.charity.backend.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.charity.backend.entity.AiFeedback;
import com.charity.backend.mapper.AiFeedbackMapper;
import com.charity.backend.service.AiFeedbackService;
import org.springframework.stereotype.Service;

@Service
public class AiFeedbackServiceImpl extends ServiceImpl<AiFeedbackMapper, AiFeedback> implements AiFeedbackService {
}
