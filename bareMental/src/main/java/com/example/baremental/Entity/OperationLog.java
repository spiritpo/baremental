package com.example.baremental.Entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 操作日志实体类
 */
@Data
@TableName("operation_logs")
public class OperationLog {
    
    @TableId("log_id")
    private String logId;  // UUID
    
    private Integer userId;
    
    private String username;
    
    private String operationType;  // CREATE, UPDATE, DELETE, QUERY
    
    private String operationModule;  // DPU管理、LUN管理、节点管理等
    
    private String operationDesc;
    
    private String operationParams;  // JSON格式
    
    private String operationResult;  // JSON格式
    
    private String ipAddress;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime operationTime;
    
    private Integer status;  // 1-成功，0-失败


}