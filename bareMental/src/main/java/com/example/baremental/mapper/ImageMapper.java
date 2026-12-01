// mapper/ImageMapper.java
package com.example.baremental.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.baremental.Entity.Image;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ImageMapper extends BaseMapper<Image> {
}
