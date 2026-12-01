package com.example.baremental.Service;

import com.example.baremental.Entity.ManageNodes;
import com.jcraft.jsch.*;
import org.apache.http.HttpEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Service
public class ServerManageNodesService {
    private static final Logger logger = LoggerFactory.getLogger(ServerManageNodesService.class);
    
    @Value("${storadm.api.base:http://localhost:8083/sfadmctl/v0}")
    private String storadmApiBase;
    @Value("${storadm.api.access_token:}")
    private String storadmAccessToken;

    /**
     * 从服务器获取管理节点列表
     */
    public List<ManageNodes> fetchNodesFromServer() {
        List<ManageNodes> nodes = new ArrayList<>();

        try {
            nodes = fetchViaHttpApi();
        } catch (Exception e) {
            logger.error("从服务器获取管理节点失败", e);
            throw new RuntimeException("获取管理节点失败: " + e.getMessage(), e);
        }

        return nodes;
    }

    /**
     * 通过HTTP API获取节点信息
     */
    private List<ManageNodes> fetchViaHttpApi() throws IOException {
        List<ManageNodes> nodes = new ArrayList<>();

        // 使用HttpClient执行HTTP请求
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            HttpGet request = new HttpGet(storadmApiBase + "/node/list");

            // 设置请求头
            request.setHeader("Accept", "application/json");
            request.setHeader("ACCESS-TOKEN", storadmAccessToken);

            // 执行请求
            try (CloseableHttpResponse response = httpClient.execute(request)) {
                HttpEntity entity = response.getEntity();
                if (entity != null) {
                    String result = EntityUtils.toString(entity);

                    // 添加日志输出原始响应
                    logger.info("API原始响应: {}", result);

                    // 解析JSON响应
                    Object parsedObj = new JSONObject(result);

                    if (parsedObj instanceof JSONObject) {
                        JSONObject jsonResponse = (JSONObject) parsedObj;

                        // 检查data字段是否存在且为对象
                        if (jsonResponse.has("data") && jsonResponse.get("data") instanceof JSONObject) {
                            JSONObject dataObj = jsonResponse.getJSONObject("data");

                            // 检查nodes字段是否存在且为数组
                            if (dataObj.has("nodes") && dataObj.get("nodes") instanceof JSONArray) {
                                JSONArray nodesArray = dataObj.getJSONArray("nodes");
                                for (int i = 0; i < nodesArray.length(); i++) {
                                    JSONObject nodeJson = nodesArray.getJSONObject(i);

                                    ManageNodes node = new ManageNodes();
                                    node.setName(nodeJson.getString("name"));

                                    // 处理addrs字段
                                    if (nodeJson.has("addrs") && nodeJson.get("addrs") instanceof JSONObject) {
                                        JSONObject addrsObj = nodeJson.getJSONObject("addrs");

                                        // 获取管理IP
                                        if (addrsObj.has("manage") && addrsObj.get("manage") instanceof JSONArray) {
                                            JSONArray manageArray = addrsObj.getJSONArray("manage");
                                            if (manageArray.length() > 0) {
                                                node.setManagementIp(manageArray.getString(0));
                                            }
                                        }

                                        // 获取映射IP
                                        if (addrsObj.has("map") && addrsObj.get("map") instanceof JSONArray) {
                                            JSONArray mapArray = addrsObj.getJSONArray("map");
                                            if (mapArray.length() > 0) {
                                                node.setMappingIp(mapArray.getString(0));
                                            }
                                        }
                                    }

                                    nodes.add(node);
                                }
                            }
                        }
                    }
                }
            }
        }

        return nodes;
    }




    /**
     * 解析单行节点信息
     */
    private ManageNodes parseNodeFromLine(String line) {

        String[] parts = line.split(",");
        if (parts.length >= 7) {
            ManageNodes node = new ManageNodes();
            node.setNodeId(Integer.parseInt(parts[0]));
            node.setName(parts[1]);
            node.setManagementIp(parts[2]);
            node.setMappingIp(parts[3]);
            node.setIpmiHost(parts[4]);
            node.setIpmiUsername(parts[5]);
            node.setIpmiPassword(parts[6]);
            return node;
        }
        return null;
    }
}
