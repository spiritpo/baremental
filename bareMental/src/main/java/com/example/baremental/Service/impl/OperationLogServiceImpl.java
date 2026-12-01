package com.example.baremental.Service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.baremental.Entity.OperationLog;
import com.example.baremental.Service.OperationLogService;
import com.example.baremental.mapper.OperationLogMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 操作日志服务实现类
 */
@Service
@Slf4j
public class OperationLogServiceImpl implements OperationLogService {
    
    @Autowired
    private OperationLogMapper operationLogMapper;
    
    @Override
    @Async
    public void saveLog(OperationLog operationLog) {
        try {
            operationLogMapper.insert(operationLog);
        } catch (Exception e) {
            log.error("保存操作日志失败: {}", e.getMessage(), e);
        }
    }
    
    @Override
    public IPage<OperationLog> getLogPage(Integer pageNum, Integer pageSize, 
                                         String username, String operationType, 
                                         String operationModule, String startTime, String endTime) {
        Page<OperationLog> page = new Page<>(pageNum, pageSize);
        return operationLogMapper.selectLogPage(page, username, operationType, operationModule, startTime, endTime);
    }
    
    @Override
    public OperationLog getLogById(String logId) {
        return operationLogMapper.selectById(logId);
    }
    
    @Override
    public void deleteLog(String logId) {
        operationLogMapper.deleteById(logId);
    }
    
    @Override
    public void deleteLogs(List<String> logIds) {
        operationLogMapper.deleteBatchIds(logIds);
    }
    
    @Override
    public void cleanExpiredLogs(Integer retentionDays) {
        LocalDateTime expiredTime = LocalDateTime.now().minusDays(retentionDays);
        QueryWrapper<OperationLog> queryWrapper = new QueryWrapper<>();
        queryWrapper.lt("operation_time", expiredTime);
        
        int deletedCount = operationLogMapper.delete(queryWrapper);
        log.info("清理过期日志完成，删除了 {} 条记录", deletedCount);
    }
}