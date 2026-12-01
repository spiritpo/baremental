//package com.example.baremental.Entity;
//
//import com.fasterxml.jackson.annotation.JsonProperty;
//import lombok.Data;
//import java.time.LocalDateTime;
//
//@Data
//public class IpmiOperationLog {
//
//    @JsonProperty("id")
//    private Long id;
//
//    @JsonProperty("nodeId")
//    private Integer nodeId;
//
//    @JsonProperty("operation")
//    private String operation; // 操作类型: status, reboot, poweron 等
//
//    @JsonProperty("command")
//    private String command; // 执行的具体命令
//
//    @JsonProperty("result")
//    private String result; // 命令执行结果
//
//    @JsonProperty("success")
//    private Boolean success; // 操作是否成功
//
//    @JsonProperty("timestamp")
//    private LocalDateTime timestamp; // 操作时间
//
//    @JsonProperty("ipmiHost")
//    private String ipmiHost; // 被操作的IPMI主机
//}
