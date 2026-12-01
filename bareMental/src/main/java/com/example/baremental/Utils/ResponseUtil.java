package com.example.baremental.Utils;

import com.example.baremental.common.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

/**
 * 响应工具类
 * 提供便捷的方法来构建统一的API响应
 */
public class ResponseUtil {
    
    /**
     * 成功响应（无数据）
     */
    public static <T> ResponseEntity<ApiResponse<T>> success() {
        return ResponseEntity.ok(ApiResponse.success());
    }
    
    /**
     * 成功响应（带数据）
     */
    public static <T> ResponseEntity<ApiResponse<T>> success(T data) {
        return ResponseEntity.ok(ApiResponse.success(data));
    }
    
    /**
     * 成功响应（自定义消息）
     */
    public static <T> ResponseEntity<ApiResponse<T>> success(String msg, T data) {
        return ResponseEntity.ok(ApiResponse.success(msg, data));
    }
    
    /**
     * 失败响应（默认500错误）
     */
    public static <T> ResponseEntity<ApiResponse<T>> error(String msg) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error(msg));
    }
    
    /**
     * 失败响应（自定义状态码）
     */
    public static <T> ResponseEntity<ApiResponse<T>> error(HttpStatus status, String msg) {
        return ResponseEntity.status(status)
                .body(ApiResponse.error(status.value(), msg));
    }
    
    /**
     * 失败响应（自定义状态码）
     */
    public static <T> ResponseEntity<ApiResponse<T>> error(Integer code, String msg) {
        HttpStatus status = HttpStatus.valueOf(code);
        return ResponseEntity.status(status)
                .body(ApiResponse.error(code, msg));
    }
    
    /**
     * 参数错误响应
     */
    public static <T> ResponseEntity<ApiResponse<T>> badRequest(String msg) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.badRequest(msg));
    }
    
    /**
     * 未授权响应
     */
    public static <T> ResponseEntity<ApiResponse<T>> unauthorized(String msg) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(ApiResponse.unauthorized(msg));
    }
    
    /**
     * 禁止访问响应
     */
    public static <T> ResponseEntity<ApiResponse<T>> forbidden(String msg) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(ApiResponse.forbidden(msg));
    }
    
    /**
     * 资源不存在响应
     */
    public static <T> ResponseEntity<ApiResponse<T>> notFound(String msg) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.notFound(msg));
    }
    
    /**
     * 创建响应（201状态码）
     */
    public static <T> ResponseEntity<ApiResponse<T>> created(T data) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("创建成功", data));
    }
    
    /**
     * 创建响应（201状态码，自定义消息）
     */
    public static <T> ResponseEntity<ApiResponse<T>> created(String msg, T data) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(msg, data));
    }
    
    /**
     * 无内容响应（204状态码）
     */
    public static <T> ResponseEntity<ApiResponse<T>> noContent() {
        return ResponseEntity.status(HttpStatus.NO_CONTENT)
                .body(ApiResponse.success("操作成功", null));
    }
    
    /**
     * 根据异常构建错误响应
     */
    public static <T> ResponseEntity<ApiResponse<T>> handleException(Exception e) {
        if (e instanceof IllegalArgumentException) {
            return badRequest(e.getMessage());
        } else if (e instanceof SecurityException) {
            return forbidden(e.getMessage());
        } else {
            return error(e.getMessage());
        }
    }
}