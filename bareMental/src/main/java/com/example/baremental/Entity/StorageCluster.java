package com.example.baremental.Entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("storage_cluster")
public class StorageCluster {

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    private String name;
}
