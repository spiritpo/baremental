// mapper/InstanceMapper.java
package com.example.baremental.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.baremental.Entity.Instance;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface InstanceMapper extends BaseMapper<Instance> {
}

