package com.example.baremental.Service.impl;

import com.example.baremental.Entity.NodeResponse;
import com.example.baremental.Entity.StorageNodes;
import com.example.baremental.Entity.dto.StorageNodesAddDto;
import com.example.baremental.Entity.dto.StorageNodesEditDto;
import com.example.baremental.Service.StorageNodesService;
import com.example.baremental.mapper.StorageNodesMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
public class StorageNodesServiceImpl implements StorageNodesService {

    @Autowired
    private StorageNodesMapper storageNodesMapper;

    @Override
    public NodeResponse getAllNodes() {
        try {
            List<StorageNodes> nodes = storageNodesMapper.selectList(null);

            // 转换为NodeResponse格式
            List<NodeResponse.DataDTO.NodesDTO> nodesDTOList = nodes.stream()
                    .map(node -> {
                        NodeResponse.DataDTO.NodesDTO.AddrsDTO addrsDTO = new NodeResponse.DataDTO.NodesDTO.AddrsDTO();
                        addrsDTO.setManage(List.of(node.getManagementIp()));
                        addrsDTO.setMap(List.of(node.getMappingIp()));

                        NodeResponse.DataDTO.NodesDTO nodesDTO = new NodeResponse.DataDTO.NodesDTO();
                        nodesDTO.setName(node.getName());
                        nodesDTO.setAddrs(addrsDTO);
                        nodesDTO.setNodeId(node.getNodeId());

                        return nodesDTO;
                    })
                    .collect(Collectors.toList());

            NodeResponse.DataDTO dataDTO = new NodeResponse.DataDTO();
            dataDTO.setNodes(nodesDTOList);

            return new NodeResponse(200, "获取成功", dataDTO);
        } catch (Exception e) {
            return new NodeResponse(500, "获取失败: " + e.getMessage(), null);
        }
    }

    @Override
    public NodeResponse addNode(StorageNodesAddDto addDto) {
        try {
            StorageNodes storageNode = new StorageNodes();
            storageNode.setName(addDto.getName());
            storageNode.setManagementIp(addDto.getManagementIp());
            storageNode.setMappingIp(addDto.getMappingIp());

            int result = storageNodesMapper.insert(storageNode);
            if (result > 0) {
                return new NodeResponse(200, "添加成功", null);
            } else {
                return new NodeResponse(500, "添加失败", null);
            }
        } catch (Exception e) {
            return new NodeResponse(500, "添加失败: " + e.getMessage(), null);
        }
    }

    @Override
    public NodeResponse updateNode(StorageNodesEditDto editDto) {
        try {
            StorageNodes storageNode = new StorageNodes();
            storageNode.setNodeId(editDto.getNodeId());
            storageNode.setName(editDto.getName());
            storageNode.setManagementIp(editDto.getManagementIp());
            storageNode.setMappingIp(editDto.getMappingIp());

            int result = storageNodesMapper.updateById(storageNode);
            if (result > 0) {
                return new NodeResponse(200, "更新成功", null);
            } else {
                return new NodeResponse(500, "更新失败", null);
            }
        } catch (Exception e) {
            return new NodeResponse(500, "更新失败: " + e.getMessage(), null);
        }
    }

    @Override
    public NodeResponse deleteNode(Integer id) {
        try {
            int result = storageNodesMapper.deleteById(id);
            if (result > 0) {
                return new NodeResponse(200, "删除成功", null);
            } else {
                return new NodeResponse(500, "删除失败", null);
            }
        } catch (Exception e) {
            return new NodeResponse(500, "删除失败: " + e.getMessage(), null);
        }
    }

    @Override
    public NodeResponse pingNode(Integer id) {
        try {
            StorageNodes node = storageNodesMapper.selectById(id);
            if (node == null) {
                return new NodeResponse(404, "节点不存在", null);
            }

            String targetIp = resolveTargetIp(node);
            if (targetIp == null) {
                return new NodeResponse(400, "节点未配置可用的管理 IP 或映射 IP", null);
            }

            PingResult pingResult = executePingCommand(targetIp);

            NodeResponse response = new NodeResponse();
            response.setCode(pingResult.isReachable() ? 200 : 500);
            response.setMsg(String.format("节点[%s] %s (目标IP: %s)",
                    node.getName(),
                    pingResult.getMessage(),
                    targetIp));

            NodeResponse.DataDTO.NodesDTO nodesDTO = new NodeResponse.DataDTO.NodesDTO();
            nodesDTO.setName(node.getName());
            nodesDTO.setNodeId(node.getNodeId());
            nodesDTO.setId(node.getNodeId());
            nodesDTO.setStatus(pingResult.isReachable() ? "reachable" : "unreachable");
            nodesDTO.setIpAddress(targetIp);

            NodeResponse.DataDTO.NodesDTO.AddrsDTO addrsDTO =
                    new NodeResponse.DataDTO.NodesDTO.AddrsDTO(
                            node.getManagementIp() == null ? Collections.emptyList() : List.of(node.getManagementIp()),
                            node.getMappingIp() == null ? Collections.emptyList() : List.of(node.getMappingIp())
                    );
            nodesDTO.setAddrs(addrsDTO);

            if (pingResult.getRawOutput() != null && !pingResult.getRawOutput().isEmpty()) {
                String detail = pingResult.getRawOutput().trim();
                if (detail.length() > 400) {
                    detail = detail.substring(0, 400) + "...";
                }
                nodesDTO.setStatus(nodesDTO.getStatus() + " | " + detail.replaceAll("\\s+", " "));
            }

            NodeResponse.DataDTO dataDTO = new NodeResponse.DataDTO();
            dataDTO.setNodes(Collections.singletonList(nodesDTO));
            response.setData(dataDTO);

            return response;
        } catch (Exception e) {
            return new NodeResponse(500, "Ping 操作失败: " + e.getMessage(), null);
        }
    }

    private String resolveTargetIp(StorageNodes node) {
        if (node == null) {
            return null;
        }
        if (!isBlank(node.getManagementIp())) {
            return node.getManagementIp();
        }
        if (!isBlank(node.getMappingIp())) {
            return node.getMappingIp();
        }
        return null;
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private PingResult executePingCommand(String ip) throws Exception {
        List<String> command = buildPingCommand(ip);
        ProcessBuilder processBuilder = new ProcessBuilder(command);
        processBuilder.redirectErrorStream(true);

        Process process = processBuilder.start();
        StringBuilder output = new StringBuilder();

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                output.append(line).append("\n");
            }
        }

        boolean finished = process.waitFor(10, TimeUnit.SECONDS);
        if (!finished) {
            process.destroyForcibly();
            return new PingResult(false, "Ping 命令超时", output.toString());
        }

        int exitCode = process.exitValue();
        boolean success = (exitCode == 0);
        String message = success ? "网络连通" : "网络不可达";
        return new PingResult(success, message, output.toString());
    }

    private List<String> buildPingCommand(String ip) {
        String os = System.getProperty("os.name").toLowerCase();
        List<String> command = new ArrayList<>();
        if (os.contains("win")) {
            command.add("cmd");
            command.add("/c");
            command.add(String.format("ping -n 2 -w 2000 %s", ip));
        } else {
            command.add("bash");
            command.add("-c");
            command.add(String.format("ping -c 2 -W 2 %s", ip));
        }
        return command;
    }

    private static class PingResult {
        private final boolean reachable;
        private final String message;
        private final String rawOutput;

        private PingResult(boolean reachable, String message, String rawOutput) {
            this.reachable = reachable;
            this.message = message;
            this.rawOutput = rawOutput;
        }

        public boolean isReachable() {
            return reachable;
        }

        public String getMessage() {
            return message;
        }

        public String getRawOutput() {
            return rawOutput;
        }
    }
}