package com.example.baremental.Entity;


import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;


@Data
@TableName("dpu_nodes")
public class DpuNodes {

    @TableId(value = "node_id",type = IdType.AUTO)
    private Integer nodeId;

    private String name;

    private String managementIp;

    // 存储网 IP，对应列 storage_network
    private String storageNetwork;

    // BMC IP，对应列 bmc_ip
    private String bmcIp;

    private String ipmiUsername;

    private String ipmiPassword;
    
    // DPU型号
    private String model;
    
    // DPU序列号
    private String snNumber;

    /**
     * DPU host IP 字段（用于存储卷名称），对应列 dpu_host_IP
     */
    @TableField("dpu_host_IP")
    private String dpuHostIP;

    /**
     * DPU os IP 字段（用于存储实例名称），对应列 dpu_os_IP
     */
    @TableField("dpu_os_IP")
    private String dpuOsIP;


}