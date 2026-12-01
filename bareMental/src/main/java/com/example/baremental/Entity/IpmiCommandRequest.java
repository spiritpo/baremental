package com.example.baremental.Entity;

import lombok.Data;

@Data
public class IpmiCommandRequest {
    private Integer nodeId;
    private String command; // 可选的自定义命令
}
