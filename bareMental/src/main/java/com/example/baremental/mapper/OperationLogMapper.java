package com.example.baremental.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.baremental.Entity.OperationLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 操作日志Mapper接口
 */
@Mapper
public interface OperationLogMapper extends BaseMapper<OperationLog> {
    
    /**
     * 分页查询操作日志
     */
    IPage<OperationLog> selectLogPage(Page<OperationLog> page,
                                     @Param("username") String username,
                                     @Param("operationType") String operationType,
                                     @Param("operationModule") String operationModule,
                                     @Param("startTime") String startTime,
                                     @Param("endTime") String endTime);
}