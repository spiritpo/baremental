package com.example.baremental.Controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.baremental.Entity.OperationLog;
import com.example.baremental.Service.OperationLogService;
import com.example.baremental.Utils.ResponseUtil;
import com.example.baremental.common.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 操作日志控制器
 */
@RestController
@RequestMapping("/operation-logs")
public class OperationLogController {
    
    @Autowired
    private OperationLogService operationLogService;
    
    /**
     * 分页查询操作日志
     */
    @GetMapping("/list")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getLogList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String operationType,
            @RequestParam(required = false) String operationModule,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime) {
        
        try {
            IPage<OperationLog> logPage = operationLogService.getLogPage(
                pageNum, pageSize, username, operationType, operationModule, startTime, endTime);
            
            Map<String, Object> data = new HashMap<>();
            data.put("records", logPage.getRecords());
            data.put("total", logPage.getTotal());
            data.put("current", logPage.getCurrent());
            data.put("size", logPage.getSize());
            data.put("pages", logPage.getPages());
            
            return ResponseUtil.success("查询成功", data);
        } catch (Exception e) {
            return ResponseUtil.error("查询失败: " + e.getMessage());
        }
    }
    
    /**
     * 查询操作日志详情
     */
    @GetMapping("/{logId}")
    public ResponseEntity<ApiResponse<OperationLog>> getLogDetail(@PathVariable String logId) {
        try {
            OperationLog operationLog = operationLogService.getLogById(logId);
            if (operationLog == null) {
                return ResponseUtil.notFound("日志不存在");
            }
            
            return ResponseUtil.success("查询成功", operationLog);
        } catch (Exception e) {
            return ResponseUtil.error("查询失败: " + e.getMessage());
        }
    }
    
    /**
     * 删除操作日志
     */
    @DeleteMapping("/{logId}")
    @com.example.baremental.annotation.OperationLog(operationType = "DELETE", operationModule = "日志管理", operationDesc = "删除操作日志")
    public ResponseEntity<ApiResponse<Void>> deleteLog(@PathVariable String logId) {
        try {
            operationLogService.deleteLog(logId);
            return ResponseUtil.success("删除成功", null);
        } catch (Exception e) {
            return ResponseUtil.error("删除失败: " + e.getMessage());
        }
    }
    
    /**
     * 批量删除操作日志
     */
    @DeleteMapping("/batch")
    @com.example.baremental.annotation.OperationLog(operationType = "DELETE", operationModule = "日志管理", operationDesc = "批量删除操作日志")
    public ResponseEntity<ApiResponse<Void>> deleteLogs(@RequestBody List<String> logIds) {
        try {
            operationLogService.deleteLogs(logIds);
            return ResponseUtil.success("批量删除成功", null);
        } catch (Exception e) {
            return ResponseUtil.error("批量删除失败: " + e.getMessage());
        }
    }
    
    /**
     * 清理过期日志
     */
    @PostMapping("/clean")
    @com.example.baremental.annotation.OperationLog(operationType = "DELETE", operationModule = "日志管理", operationDesc = "清理过期日志")
    public ResponseEntity<ApiResponse<Void>> cleanExpiredLogs(
            @RequestParam(defaultValue = "30") Integer retentionDays) {
        try {
            operationLogService.cleanExpiredLogs(retentionDays);
            return ResponseUtil.success("清理过期日志成功", null);
        } catch (Exception e) {
            return ResponseUtil.error("清理过期日志失败: " + e.getMessage());
        }
    }
}