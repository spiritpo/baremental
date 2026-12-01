//package com.example.baremental.Service.impl;
//
//import com.example.baremental.Entity.IpmiOperationLog;
//import com.example.baremental.Service.IpmiLogService;
//import org.springframework.stereotype.Service;
//import java.util.ArrayList;
//import java.util.List;
//import java.util.concurrent.CopyOnWriteArrayList;
//import java.util.stream.Collectors;
//
//@Service
//public class IpmiLogServiceImpl implements IpmiLogService {
//
//    // 使用内存存储日志，实际项目中应使用数据库
//    private final List<IpmiOperationLog> logs = new CopyOnWriteArrayList<>();
//
//    @Override
//    public void logOperation(IpmiOperationLog log) {
//        log.setTimestamp(java.time.LocalDateTime.now());
//        logs.add(log);
//        // 限制日志数量，防止内存溢出
//        if (logs.size() > 10000) {
//            logs.remove(0);
//        }
//    }
//
//    @Override
//    public List<IpmiOperationLog> getLogsByNodeId(Integer nodeId) {
//        return logs.stream()
//                .filter(log -> log.getNodeId().equals(nodeId))
//                .collect(Collectors.toList());
//    }
//
//    @Override
//    public List<IpmiOperationLog> getLogsByOperation(String operation) {
//        return logs.stream()
//                .filter(log -> operation.equals(log.getOperation()))
//                .collect(Collectors.toList());
//    }
//
//    // 获取所有日志（用于测试）
//    public List<IpmiOperationLog> getAllLogs() {
//        return new ArrayList<>(logs);
//    }
//}
