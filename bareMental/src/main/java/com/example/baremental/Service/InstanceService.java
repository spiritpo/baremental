// Service/InstanceService.java
package com.example.baremental.Service;

import com.example.baremental.Entity.Instance;
import com.example.baremental.Entity.dto.InstanceCreateDto;
import com.example.baremental.Entity.dto.InstanceEditDto;

import java.util.List;

/**
 * 实例服务接口
 */
public interface InstanceService {

    /**
     * 创建实例
     * 流程：
     * 1. 根据镜像文件名构建卷名
     * 2. 创建卷映射（卷大小至少30G，节点为3个）
     * 3. 上传镜像到upload目录
     * 4. 导入到刚刚创建的卷成为母盘
     * 5. 通过storadm cluster lun clone命令克隆实例
     */
    Instance createInstance(InstanceCreateDto createDto) throws Exception;

    /**
     * 获取实例列表
     */
    List<Instance> getAllInstances();

    /**
     * 获取实例详情
     */
    Instance getInstanceById(Integer instanceId);

    /**
     * 编辑实例
     */
    Instance updateInstance(InstanceEditDto editDto);

    /**
     * 删除实例
     */
    boolean deleteInstance(Integer instanceId) throws Exception;

    /**
     * 挂载卷
     */
    boolean mountVolume(Integer instanceId, String volumeId) throws Exception;

    /**
     * 挂载实例到服务器
     * 将实例挂载到服务器上，挂载成功后更新实例状态
     */
    boolean mountInstance(Integer instanceId) throws Exception;

    /**
     * 启动实例
     */
    boolean startInstance(Integer instanceId) throws Exception;

    /**
     * 异步启动实例（立即返回，后台执行）
     */
    void startInstanceAsync(Integer instanceId);

    /**
     * 获取启动进度阶段标识
     */
    String getStartProgress(Integer instanceId);

    /**
     * 同步数据库中的实例运行状态（根据实际挂载结果）
     */
    void syncInstanceStatuses();
}

