package com.example.baremental.Service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.baremental.Entity.OperationLog;

/**
 * 操作日志服务接口
 */
public interface OperationLogService {
    
    /**
     * 保存操作日志
     */
    void saveLog(OperationLog operationLog);
    
    /**
     * 分页查询操作日志
     */
    IPage<OperationLog> getLogPage(Integer pageNum, Integer pageSize, 
                                   String username, String operationType, 
                                   String operationModule, String startTime, String endTime);
    
    /**
     * 根据ID查询操作日志详情
     */
    OperationLog getLogById(String logId);
    
    /**
     * 删除操作日志
     */
    void deleteLog(String logId);
    
    /**
     * 批量删除操作日志
     */
    void deleteLogs(java.util.List<String> logIds);
    
    /**
     * 清理过期日志（保留指定天数）
     */
    void cleanExpiredLogs(Integer retentionDays);
}