package com.expressstation.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.expressstation.mapper.OperationLogMapper;
import com.expressstation.model.entity.OperationLog;
import com.expressstation.service.OperationLogService;
import org.springframework.stereotype.Service;

@Service
public class OperationLogServiceImpl extends ServiceImpl<OperationLogMapper, OperationLog> implements OperationLogService {
}
