package com.example.baremental.Service;

import com.example.baremental.Entity.IpmiCommandRequest;
import com.example.baremental.Entity.IpmiResponse;

public interface IpmiService {

    /**
     * 开机
     */
    IpmiResponse powerOn(Integer nodeId);

    /**
     * 关机
     */
    IpmiResponse powerOff(Integer nodeId);

    /**
     * 软关机
     */
    IpmiResponse powerSoft(Integer nodeId);

    /**
     * 强制重启
     */
    IpmiResponse powerCycle(Integer nodeId);

    /**
     * 硬件复位
     */
    IpmiResponse powerReset(Integer nodeId);

    /**
     * 查询电源状态
     */
    IpmiResponse getStatus(Integer nodeId);

    /**
     * 执行自定义命令
     */
    IpmiResponse executeCommand(IpmiCommandRequest request);
}
