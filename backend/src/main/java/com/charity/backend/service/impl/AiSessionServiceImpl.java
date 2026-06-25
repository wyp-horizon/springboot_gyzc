package com.charity.backend.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.charity.backend.entity.AiSession;
import com.charity.backend.mapper.AiSessionMapper;
import com.charity.backend.service.AiSessionService;
import org.springframework.stereotype.Service;

@Service
public class AiSessionServiceImpl extends ServiceImpl<AiSessionMapper, AiSession> implements AiSessionService {
}
