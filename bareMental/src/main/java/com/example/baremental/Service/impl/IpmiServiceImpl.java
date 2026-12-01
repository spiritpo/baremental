package com.example.baremental.Service.impl;

import com.example.baremental.Entity.DpuNodes;
import com.example.baremental.Entity.IpmiCommandRequest;
import com.example.baremental.Entity.IpmiResponse;
import com.example.baremental.Exception.SshCommandException;
import com.example.baremental.Executor.SshExecutor;
import com.example.baremental.Service.IpmiService;
import com.example.baremental.mapper.DpuNodesMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

@Slf4j
@Service
public class IpmiServiceImpl implements IpmiService {

    @Autowired
    private SshExecutor sshExecutor;

    @Autowired
    private DpuNodesMapper dpuNodesMapper;

    @Override
    public IpmiResponse powerOn(Integer nodeId) {
        return executeIpmiCommand(nodeId, "chassis power on");
    }

    @Override
    public IpmiResponse powerOff(Integer nodeId) {
        return executeIpmiCommand(nodeId, "chassis power off");
    }

    @Override
    public IpmiResponse powerSoft(Integer nodeId) {
        return executeIpmiCommand(nodeId, "chassis power soft");
    }

    @Override
    public IpmiResponse powerCycle(Integer nodeId) {
        return executeIpmiCommand(nodeId, "chassis power cycle");
    }

    @Override
    public IpmiResponse powerReset(Integer nodeId) {
        return executeIpmiCommand(nodeId, "chassis power reset");
    }

    @Override
    public IpmiResponse getStatus(Integer nodeId) {
        return executeIpmiCommand(nodeId, "chassis power status");
    }

    @Override
    public IpmiResponse executeCommand(IpmiCommandRequest request) {
        return executeIpmiCommand(request.getNodeId(), request.getCommand());
    }

    private IpmiResponse executeIpmiCommand(Integer nodeId, String command) {
        IpmiResponse response = new IpmiResponse();

        try {
            // 获取节点信息
            DpuNodes node = dpuNodesMapper.selectById(nodeId);
            if (node == null) {
                response.setCode(404);
                response.setMsg("节点不存在");
                return response;
            }

            // 构建IPMI命令
            String fullCommand = buildIpmiCommand(node, command);

            // 执行SSH命令
            String result = executeSshCommand(fullCommand);

            response.setCode(200);
            response.setMsg("操作成功");
            response.setData(result);

            log.info("IPMI命令执行成功: {} on node {}", command, nodeId);
        } catch (Exception e) {
            response.setCode(500);
            response.setMsg("操作失败: " + e.getMessage());
            log.error("IPMI命令执行失败: {} on node {}, error: {}", command, nodeId, e.getMessage());
        }

        return response;
    }

    private String buildIpmiCommand(DpuNodes node, String command) {
        StringBuilder cmdBuilder = new StringBuilder();
        cmdBuilder.append("ipmitool");

        // 添加接口类型
        cmdBuilder.append(" -I lanplus");

        String host = node.getBmcIp() != null && !node.getBmcIp().trim().isEmpty()
                ? node.getBmcIp().trim()
                : node.getManagementIp();
        cmdBuilder.append(" -H ").append(host);

        // 添加认证信息
        cmdBuilder.append(" -U ").append(node.getIpmiUsername());
        cmdBuilder.append(" -P ").append(node.getIpmiPassword());

        // 添加具体命令
        cmdBuilder.append(" ").append(command);

        return cmdBuilder.toString();
    }

    private String executeSshCommand(String command) throws IOException, SshCommandException {
        ch.ethz.ssh2.Session session = sshExecutor.createSession();
        try {
            session.execCommand(command);

            // 读取输出
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(session.getStdout())
            );

            StringBuilder output = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                output.append(line).append("\n");
            }

            // 读取错误输出
            BufferedReader errorReader = new BufferedReader(
                    new InputStreamReader(session.getStderr())
            );

            StringBuilder errorOutput = new StringBuilder();
            String errorLine;
            while ((errorLine = errorReader.readLine()) != null) {
                errorOutput.append(errorLine).append("\n");
            }

            // 检查退出状态
            Integer exitStatus = session.getExitStatus();
            if (exitStatus != null && exitStatus != 0) {
                throw new SshCommandException(
                        "Command execution failed with exit code: " + exitStatus,
                        errorOutput.toString()
                );
            }

            return output.toString();
        } finally {
            session.close();
        }
    }
}
