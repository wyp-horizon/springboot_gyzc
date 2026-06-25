package com.charity.backend.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.charity.backend.entity.ProjectExtension;
import com.charity.backend.mapper.ProjectExtensionMapper;
import com.charity.backend.service.ProjectExtensionService;
import org.springframework.stereotype.Service;

@Service
public class ProjectExtensionServiceImpl extends ServiceImpl<ProjectExtensionMapper, ProjectExtension> implements ProjectExtensionService {
}
