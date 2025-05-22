package com.newgrand.service.mp.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.newgrand.domain.po.ProjectTable;
import com.newgrand.mapper.ProjectTableMapper;
import com.newgrand.service.mp.ProjectTableService;
import org.springframework.stereotype.Service;

@Service
public class ProjectTableServiceImpl extends ServiceImpl<ProjectTableMapper, ProjectTable> implements ProjectTableService {
}
