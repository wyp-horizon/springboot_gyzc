package com.charity.backend.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.charity.backend.entity.AiKnowledge;
import com.charity.backend.mapper.AiKnowledgeMapper;
import com.charity.backend.service.AiKnowledgeService;
import org.springframework.stereotype.Service;

@Service
public class AiKnowledgeServiceImpl extends ServiceImpl<AiKnowledgeMapper, AiKnowledge> implements AiKnowledgeService {
}
