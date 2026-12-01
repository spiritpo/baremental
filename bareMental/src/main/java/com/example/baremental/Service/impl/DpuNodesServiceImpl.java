package com.example.baremental.Service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.baremental.Entity.DpuNodes;
import com.example.baremental.Entity.dto.DpuNodesAddDto;
import com.example.baremental.Entity.dto.DpuNodesEditDto;
import com.example.baremental.mapper.DpuNodesMapper;
import com.example.baremental.Service.DpuNodesService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.example.baremental.Entity.NodeResponse;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class DpuNodesServiceImpl implements DpuNodesService {

    @Autowired
    private DpuNodesMapper dpuNodesMapper;

    @Override
    public NodeResponse addNode(DpuNodesAddDto addDto) {
        if (addDto == null) {
            return NodeResponse.error("参数不能为空");
        }
        DpuNodes dpuNodes = new DpuNodes();
        BeanUtils.copyProperties(addDto, dpuNodes);

        // 设置新添加的非必填字段
        dpuNodes.setModel(addDto.getModel());
        dpuNodes.setSnNumber(addDto.getSnNumber());

        int result = dpuNodesMapper.insert(dpuNodes);
        if (result > 0) {
            return NodeResponse.success("节点添加成功");
        } else {
            return NodeResponse.error("节点添加失败");
        }
    }

    @Override
    public NodeResponse updateNode(DpuNodesEditDto editDto) {
        if (editDto == null) {
            return NodeResponse.error("参数不能为空");
        }
        DpuNodes dpuNodes = new DpuNodes();
        BeanUtils.copyProperties(editDto, dpuNodes);

        // 设置新添加的非必填字段
        dpuNodes.setModel(editDto.getModel());
        dpuNodes.setSnNumber(editDto.getSnNumber());

        int result = dpuNodesMapper.updateById(dpuNodes);
        if (result > 0) {
            return NodeResponse.success("节点更新成功");
        } else {
            return NodeResponse.error("节点更新失败");
        }
    }

    @Override
    public NodeResponse deleteNode(Integer id) {
        int result = dpuNodesMapper.deleteById(id);
        if (result > 0) {
            return NodeResponse.success("节点删除成功");
        } else {
            return NodeResponse.error("节点删除失败");
        }
    }

    @Override
    public NodeResponse getAllNodes() {
        List<DpuNodes> nodes = dpuNodesMapper.selectList(null);
        List<Map<String, Object>> resultList = new ArrayList<>();
        for (DpuNodes node : nodes) {
            Map<String, Object> map = new HashMap<>();
            map.put("node_id", node.getNodeId());
            map.put("name", node.getName());
            map.put("management_ip", node.getManagementIp());
            map.put("storage_network", node.getStorageNetwork());
            map.put("bmc_ip", node.getBmcIp());
            map.put("ipmi_username", node.getIpmiUsername());
            map.put("ipmi_password", node.getIpmiPassword());
            // 添加新字段到返回结果
            map.put("model", node.getModel());
            map.put("sn_number", node.getSnNumber());
            map.put("dpu_host_IP", node.getDpuHostIP());
            map.put("dpu_os_IP", node.getDpuOsIP());
            resultList.add(map);
        }
        Map<String, Object> result = new HashMap<>();
        result.put("nodes", resultList);
        return NodeResponse.success(result);
    }

    @Override
    public NodeResponse updateHostMountByStorageNetwork(String storageNetwork, String volumeName) {
        QueryWrapper<DpuNodes> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("storage_network", storageNetwork);
        List<DpuNodes> nodes = dpuNodesMapper.selectList(queryWrapper);
        if (nodes.isEmpty()) {
            return NodeResponse.error("未找到匹配的节点");
        }
        DpuNodes node = nodes.get(0);
        node.setDpuHostIP(volumeName);
        int result = dpuNodesMapper.updateById(node);
        if (result > 0) {
            return NodeResponse.success("挂载信息更新成功");
        } else {
            return NodeResponse.error("挂载信息更新失败");
        }
    }

    @Override
    public NodeResponse updateOsMountByNodeId(Integer nodeId, String instanceName) {
        DpuNodes node = dpuNodesMapper.selectById(nodeId);
        if (node == null) {
            return NodeResponse.error("未找到匹配的节点");
        }
        node.setDpuOsIP(instanceName);
        int result = dpuNodesMapper.updateById(node);
        if (result > 0) {
            return NodeResponse.success("挂载信息更新成功");
        } else {
            return NodeResponse.error("挂载信息更新失败");
        }
    }
}
