package com.example.baremental.aspect;

import com.example.baremental.Entity.OperationLog;
import com.example.baremental.Service.OperationLogService;
import com.example.baremental.Utils.JwtUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.lang.reflect.Field;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 操作日志切面
 */
@Aspect
@Component
@Slf4j
public class OperationLogAspect {
    
    @Autowired
    private OperationLogService operationLogService;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    private final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    
    @Pointcut("@annotation(com.example.baremental.annotation.OperationLog)")
    public void operationLogPointCut() {}
    
    /**
     * 操作成功后记录日志
     */
    @AfterReturning(value = "operationLogPointCut() && @annotation(logAnnotation)", returning = "result")
    public void doAfterReturning(JoinPoint joinPoint, com.example.baremental.annotation.OperationLog logAnnotation, Object result) {
        try {
            //成功返回result，无errorMsg
            recordOperationLog(joinPoint, logAnnotation, result, 1, null);
        } catch (Exception e) {
            log.error("记录操作成功日志失败", e);
        }
    }
    
    /**
     * 操作异常后记录日志
     */
    @AfterThrowing(value = "operationLogPointCut() && @annotation(logAnnotation)", throwing = "exception")
    public void doAfterThrowing(JoinPoint joinPoint, com.example.baremental.annotation.OperationLog logAnnotation, Exception exception) {
        try {
            //异常返回errorMsg，无result
            recordOperationLog(joinPoint, logAnnotation, null, 0, exception.getMessage());
        } catch (Exception e) {
            log.error("记录操作异常日志失败", e);
        }
    }
    
    /**
     * 记录操作日志
     */
    private void recordOperationLog(JoinPoint joinPoint, com.example.baremental.annotation.OperationLog logAnnotation, 
                                   Object result, Integer status, String errorMsg) {
        try {
            // 获取请求信息
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes == null) {
                return;
            }
            
            HttpServletRequest request = attributes.getRequest();
            
            // 获取用户信息
            String token = getTokenFromRequest(request);
            String username = "anonymous";
            Integer userId = null;
            
            if (token != null && jwtUtil.isValidToken(token)) {
                username = jwtUtil.getUsernameFromToken(token);
                userId = jwtUtil.getUserIdFromToken(token);
            }


            
            // 构建操作日志
            OperationLog operationLog = new OperationLog();
            operationLog.setLogId(UUID.randomUUID().toString().replace("-", ""));
            operationLog.setUserId(userId);
            operationLog.setUsername(username);
            operationLog.setOperationType(logAnnotation.operationType());
            operationLog.setOperationModule(logAnnotation.operationModule());
            operationLog.setOperationDesc(logAnnotation.operationDesc());
            operationLog.setIpAddress(getClientIpAddress(request));
            operationLog.setOperationTime(LocalDateTime.now());
            operationLog.setStatus(status);
            
            // 记录请求参数
            if (logAnnotation.recordParams()) {
                Object[] args = joinPoint.getArgs();
                if (args != null && args.length > 0) {
                    Object[] sanitizedArgs = sanitizePasswordFields(args);
                    operationLog.setOperationParams(objectMapper.writeValueAsString(sanitizedArgs));
                }
            }
            
            // 记录返回结果或错误信息
            if (status == 1 && logAnnotation.recordResult() && result != null) {
                operationLog.setOperationResult(objectMapper.writeValueAsString(result));
            } else if (status == 0 && errorMsg != null) {
                operationLog.setOperationResult(errorMsg);
            }
            
            // 异步保存日志
            operationLogService.saveLog(operationLog);
            
        } catch (Exception e) {
            log.error("构建操作日志失败", e);
        }
    }
    
    /**
     * 从请求中获取Token
     */
    private String getTokenFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
    
    /**
     * 获取客户端IP地址
     * 
     * 当Web应用部署在负载均衡器或反向代理（如Nginx）后面时，直接通过request.getRemoteAddr()获取到的IP地址
     * 是代理服务器的IP，而不是客户端的真实IP。为了获取客户端的真实IP，需要检查特定的HTTP请求头。
     * 
     * 该方法按优先级顺序检查以下请求头来获取客户端IP：
     * 1. X-Forwarded-For: 由RFC 7239定义的标准HTTP头，包含客户端IP及代理链路中所有代理的IP。
     *    格式为 "client, proxy1, proxy2"，第一个IP是客户端真实IP。
     * 2. X-Real-IP: 一些代理服务器使用的非标准头，通常包含客户端的真实IP。
     * 3. getRemoteAddr(): 如果以上头都不存在，则使用该方法获取直接连接到服务器的客户端IP。
     */
    private String getClientIpAddress(HttpServletRequest request) {
        // 1. 检查X-Forwarded-For头
        // 这是RFC 7239定义的标准头，用于标识客户端的原始IP地址以及代理服务器的IP地址链
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty() && !"unknown".equalsIgnoreCase(xForwardedFor)) {
            // X-Forwarded-For格式为 "client, proxy1, proxy2"
            // 第一个IP地址是原始客户端的IP地址
            return xForwardedFor.split(",")[0].trim();
        }
        
        // 2. 检查X-Real-IP头
        // 一些代理服务器（如Nginx）使用这个非标准头来传递客户端真实IP
        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty() && !"unknown".equalsIgnoreCase(xRealIp)) {
            return xRealIp;
        }
        
        // 3. 如果以上头都不存在，则使用getRemoteAddr()获取直接连接的客户端IP
        // 在没有代理的情况下，这会返回客户端的真实IP
        // 但在有代理的情况下，这会返回最后一个代理服务器的IP
        return request.getRemoteAddr();
    }
    
    /**
     * 脱敏处理参数中的密码字段
     * 将password相关字段的值替换为"******"
     */
    private Object[] sanitizePasswordFields(Object[] args) {
        if (args == null || args.length == 0) {
            return args;
        }
        
        Object[] sanitizedArgs = new Object[args.length];
        for (int i = 0; i < args.length; i++) {
            sanitizedArgs[i] = sanitizeObject(args[i]);
        }
        return sanitizedArgs;
    }
    
    /**
     * 脱敏处理单个对象中的密码字段
     */
    private Object sanitizeObject(Object obj) {
        if (obj == null) {
            return null;
        }
        
        try {
            // 处理Map类型
            if (obj instanceof Map) {
                @SuppressWarnings("unchecked")
                Map<String, Object> map = (Map<String, Object>) obj;
                Map<String, Object> sanitizedMap = new java.util.HashMap<>(map);
                
                for (Map.Entry<String, Object> entry : sanitizedMap.entrySet()) {
                    String key = entry.getKey();
                    if (key != null && key.toLowerCase().contains("password")) {
                        sanitizedMap.put(key, "******");
                    }
                }
                return sanitizedMap;
            }
            
            // 处理普通对象
            // 先转换为JSON，然后处理password字段
            String jsonString = objectMapper.writeValueAsString(obj);
            JsonNode jsonNode = objectMapper.readTree(jsonString);
            
            if (jsonNode.isObject()) {
                ObjectNode objectNode = (ObjectNode) jsonNode;
                sanitizeJsonNode(objectNode);
                return objectMapper.treeToValue(objectNode, Object.class);
            }
            
            return obj;
        } catch (Exception e) {
            log.warn("脱敏处理参数失败，返回原始对象", e);
            return obj;
        }
    }
    
    /**
     * 递归处理JSON节点中的password字段
     */
    private void sanitizeJsonNode(ObjectNode objectNode) {
        objectNode.fieldNames().forEachRemaining(fieldName -> {
            if (fieldName.toLowerCase().contains("password")) {
                objectNode.put(fieldName, "******");
            } else {
                JsonNode childNode = objectNode.get(fieldName);
                if (childNode.isObject()) {
                    sanitizeJsonNode((ObjectNode) childNode);
                }
            }
        });
    }
}