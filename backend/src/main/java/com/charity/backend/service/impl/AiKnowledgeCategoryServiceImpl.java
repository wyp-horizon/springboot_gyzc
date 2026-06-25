package com.charity.backend.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.charity.backend.entity.AiKnowledgeCategory;
import com.charity.backend.mapper.AiKnowledgeCategoryMapper;
import com.charity.backend.service.AiKnowledgeCategoryService;
import org.springframework.stereotype.Service;

@Service
public class AiKnowledgeCategoryServiceImpl extends ServiceImpl<AiKnowledgeCategoryMapper, AiKnowledgeCategory> implements AiKnowledgeCategoryService {
}
