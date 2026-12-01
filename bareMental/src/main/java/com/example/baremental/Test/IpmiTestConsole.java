//package com.example.baremental.Test;
//
//import com.example.baremental.Entity.IpmiCommandRequest;
//import com.example.baremental.Entity.IpmiResponse;
//import com.example.baremental.Service.IpmiService;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.CommandLineRunner;
//import org.springframework.stereotype.Component;
//
///**
// * IPMI功能测试类
// * 用于在控制台测试IPMI各项功能
// */
//@Component
//public class IpmiTestConsole implements CommandLineRunner {
//
//    @Autowired
//    private IpmiService ipmiService;
//
//    @Override
//    public void run(String... args) throws Exception {
//        System.out.println("=== IPMI功能测试开始 ===");
//
//        // 测试节点ID（请根据实际情况修改）
//        Integer testNodeId = 113;
//
//        // 1. 测试获取IPMI设备状态
//        System.out.println("\n1. 测试获取IPMI设备状态:");
//        try {
//            IpmiResponse statusResponse = ipmiService.getStatus(testNodeId);
//            printResponse(statusResponse);
//        } catch (Exception e) {
//            System.err.println("获取状态失败: " + e.getMessage());
//        }
//
//        // 2. 测试执行自定义IPMI命令
//        System.out.println("\n2. 测试执行自定义IPMI命令:");
//        try {
//            IpmiCommandRequest commandRequest = new IpmiCommandRequest();
//            commandRequest.setNodeId(testNodeId);
//            commandRequest.setCommand("lan print");
//            IpmiResponse commandResponse = ipmiService.executeCommand(commandRequest);
//            printResponse(commandResponse);
//        } catch (Exception e) {
//            System.err.println("执行命令失败: " + e.getMessage());
//        }
//
//        // 3. 测试重启IPMI设备
//        System.out.println("\n3. 测试重启IPMI设备:");
//        try {
//            IpmiResponse rebootResponse = ipmiService.reboot(testNodeId);
//            printResponse(rebootResponse);
//        } catch (Exception e) {
//            System.err.println("重启失败: " + e.getMessage());
//        }
//
//        // 4. 测试开启IPMI设备
//        System.out.println("\n4. 测试开启IPMI设备:");
//        try {
//            IpmiResponse powerOnResponse = ipmiService.powerOn(testNodeId);
//            printResponse(powerOnResponse);
//        } catch (Exception e) {
//            System.err.println("开机失败: " + e.getMessage());
//        }
//
//        // 5. 测试关闭IPMI设备
//        System.out.println("\n5. 测试关闭IPMI设备:");
//        try {
//            IpmiResponse powerOffResponse = ipmiService.powerOff(testNodeId);
//            printResponse(powerOffResponse);
//        } catch (Exception e) {
//            System.err.println("关机失败: " + e.getMessage());
//        }
//
//        System.out.println("\n=== IPMI功能测试结束 ===");
//    }
//
//    /**
//     * 打印响应结果
//     * @param response IPMI响应对象
//     */
//    private void printResponse(IpmiResponse response) {
//        if (response != null) {
//            System.out.println("  Code: " + response.getCode());
//            System.out.println("  Message: " + response.getMsg());
//            System.out.println("  Data: " + response.getData());
//        } else {
//            System.out.println("  响应为空");
//        }
//    }
//}
