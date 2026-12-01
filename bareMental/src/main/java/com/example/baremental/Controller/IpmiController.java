package com.example.baremental.Controller;

import com.example.baremental.Entity.IpmiCommandRequest;
import com.example.baremental.Entity.IpmiResponse;
import com.example.baremental.Service.IpmiService;
import com.example.baremental.annotation.OperationLog;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/ipmi")
public class IpmiController {

    @Autowired
    private IpmiService ipmiService;

    /**
     * 开机
     */
    @PostMapping("/power/on/{nodeId}")
    @OperationLog(operationType = "UPDATE", operationModule = "IPMI管理", operationDesc = "开启服务器电源")
    public IpmiResponse powerOn(@PathVariable Integer nodeId) {
        return ipmiService.powerOn(nodeId);
    }

    /**
     * 关机
     */
    @PostMapping("/power/off/{nodeId}")
    @OperationLog(operationType = "UPDATE", operationModule = "IPMI管理", operationDesc = "关闭服务器电源")
    public IpmiResponse powerOff(@PathVariable Integer nodeId) {
        return ipmiService.powerOff(nodeId);
    }

    /**
     * 软关机
     */
    @PostMapping("/power/soft/{nodeId}")
    @OperationLog(operationType = "UPDATE", operationModule = "IPMI管理", operationDesc = "软关机服务器")
    public IpmiResponse powerSoft(@PathVariable Integer nodeId) {
        return ipmiService.powerSoft(nodeId);
    }

    /**
     * 强制重启
     */
    @PostMapping("/cycle-reboot/{nodeId}")
    @OperationLog(operationType = "UPDATE", operationModule = "IPMI管理", operationDesc = "强制重启服务器")
    public IpmiResponse powerCycle(@PathVariable Integer nodeId) {
        return ipmiService.powerCycle(nodeId);
    }

    /**
     * 硬件复位
     */
    @PostMapping("/reset-reboot/{nodeId}")
    @OperationLog(operationType = "UPDATE", operationModule = "IPMI管理", operationDesc = "硬件复位服务器")
    public IpmiResponse powerReset(@PathVariable Integer nodeId) {
        return ipmiService.powerReset(nodeId);
    }

    /**
     * 查询电源状态
     */
    @GetMapping("/status/{nodeId}")
    @OperationLog(operationType = "QUERY", operationModule = "IPMI管理", operationDesc = "查询服务器电源状态")
    public IpmiResponse getStatus(@PathVariable Integer nodeId) {
        return ipmiService.getStatus(nodeId);
    }

    /**
     * 执行自定义命令
     */
    @PostMapping("/execute")
    @OperationLog(operationType = "UPDATE", operationModule = "IPMI管理", operationDesc = "执行自定义IPMI命令")
    public IpmiResponse executeCommand(@RequestBody IpmiCommandRequest request) {
        return ipmiService.executeCommand(request);
    }
}
