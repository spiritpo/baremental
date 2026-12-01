package com.example.baremental.Entity;


import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;


@Data
@TableName("manage_nodes")
public class ManageNodes {

    @TableId(value = "node_id",type = IdType.AUTO)
    private Integer nodeId;

    private String name;

    private String managementIp;

    private String mappingIp;

    private String ipmiHost;

    private String ipmiUsername;

    private String ipmiPassword;


}
