package com.example.baremental.Service;

import com.example.baremental.Entity.*;
import com.example.baremental.Executor.SshExecutor;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;


//使用ssh服务
@Service
public class LinuxCommandService {

    private final SshExecutor sshExecutor;
    private static final ObjectMapper objectMapper = new ObjectMapper();
    private static final String DPU_URL_TEMPLATE = "https://%s:%d/initiator";
    @Value("${storadm.api.base:http://localhost:8083/sfadmctl/v0}")
    private String storadmApiBase;
    @Value("${storadm.api.access_token:}")
    private String storadmAccessToken;
    @Value("${dpu.api.port:8081}")
    private int dpuApiPort;
    @Value("${dpu.api.access_token:}")
    private String dpuAccessToken;
    @Value("${storagemgr.path:storadm}")
    private String storageManagerPath;


    @Autowired
    public LinuxCommandService(SshExecutor sshExecutor) {
        this.sshExecutor = sshExecutor;
    }

    public LunResponse getLun() throws Exception {
        String url = storadmApiBase + "/maptargets/list";
        String command = String.format("curl --request GET -H 'Accept: application/json' -H 'ACCESS-TOKEN: %s' -w \"\\n#-> HTTP_CODE = <%%{http_code}>\\n\" %s", storadmAccessToken, url);
        return sshExecutor.executeCommand(command, LunResponse.class);
    }

    public LunCreateResponse createLun(List<LunCreateRequest> lunCreateRequest) throws Exception {
        // 验证LUN名称
        if (lunCreateRequest != null) {
            for (LunCreateRequest request : lunCreateRequest) {
                if (request.getLun() != null && request.getLun().getName() != null) {
                    String name = request.getLun().getName();
                    if (!name.matches("^[a-zA-Z0-9_-]+$")) {
                        throw new IllegalArgumentException("LUN名称只能包含数字、字母（大小写）、“-”和“_”");
                    }
                }
            }
        }

        String jsonBody = objectMapper.writeValueAsString(lunCreateRequest);
        String url = storadmApiBase + "/maptargets/create";
        String command = String.format(
                "curl --request POST -H 'Accept: application/json' -H 'ACCESS-TOKEN: %s' -w \"\\n#-> HTTP_CODE = <%%{http_code}>\\n\" %s --data '%s'",
                storadmAccessToken, url, jsonBody
        );
        System.out.println(command);
        return sshExecutor.executeCommand(command, LunCreateResponse.class);
    }

    public LunResponse queryLun(List<LunQueryRequest> lunQueryRequest) throws Exception {
        String jsonBody = objectMapper.writeValueAsString(lunQueryRequest);
        String url = storadmApiBase + "/maptargets/info";
        String command = String.format(
                "curl --request POST -H 'Accept: application/json' -H 'ACCESS-TOKEN: %s' -w \"\\n#-> HTTP_CODE = <%%{http_code}>\\n\" %s --data '%s'",
                storadmAccessToken, url, jsonBody
        );
        System.out.println(command);
        return sshExecutor.executeCommand(command, LunResponse.class);
    }

    public LunRemoveResponse deleteLun(List<LunQueryRequest> lunQueryRequest) throws Exception {
        String jsonBody = objectMapper.writeValueAsString(lunQueryRequest);
        String url = storadmApiBase + "/maptargets/remove";
        String command = String.format(
                "curl --request DELETE -H 'Accept: application/json' -H 'ACCESS-TOKEN: %s' -w \"\\n#-> HTTP_CODE = <%%{http_code}>\\n\" %s --data '%s'",
                storadmAccessToken, url, jsonBody
        );
        System.out.println(command);
        return sshExecutor.executeCommand(command, LunRemoveResponse.class);
    }

    public String removeLunVolume(String device, String lunName) throws Exception {
        if (device == null || !device.matches("^/?[a-zA-Z0-9/_-]+$")) {
            throw new IllegalArgumentException("无效的设备名称");
        }
        if (lunName == null || !lunName.matches("^[a-zA-Z0-9._-]+$")) {
            throw new IllegalArgumentException("无效的LUN名称");
        }
        String command = String.format("%s cluster lun remove -d %s -l %s", storageManagerPath, device, lunName);
        System.out.println(command);
        return sshExecutor.executeCommand(command);
    }

    public DpuResponse getDpu() throws Exception {
        throw new UnsupportedOperationException("Use getDpuByHost(host) instead");
    }

    public DpuResponse getDpuByHost(String host) throws Exception {
        String url = String.format(DPU_URL_TEMPLATE, host, dpuApiPort);
        String command = String.format("curl -k --request GET -H 'Accept: application/json' -H 'ACCESS-TOKEN:%s' -w \"\\n#->HTTP_CODE=<%%{http_code}>\\n\" %s", dpuAccessToken, url);
        return sshExecutor.executeCommand(command, DpuResponse.class);
    }

    public DpuResponse createDpu(DpuCreateRequest dpuCreateRequest) throws Exception {
        throw new UnsupportedOperationException("Use createDpu(dpuCreateRequest, host) instead");
    }

    public DpuResponse createDpu(DpuCreateRequest dpuCreateRequest, String host) throws Exception {
        String jsonBody = objectMapper.writeValueAsString(dpuCreateRequest);
        String url = String.format(DPU_URL_TEMPLATE, host, dpuApiPort);
        String command = String.format(
                "curl -k --request POST -H 'Accept: application/json' -H 'ACCESS-TOKEN: %s' -w \"\\n#-> HTTP_CODE = <%%{http_code}>\\n\" %s --data '%s'",
                dpuAccessToken, url, jsonBody
        );
        System.out.println(command);
        return sshExecutor.executeCommand(command, DpuResponse.class);
    }
    
    public DpuResponse createDpuSimple(String nqnName, String device, String host) throws Exception {
        String url = String.format(DPU_URL_TEMPLATE, host, dpuApiPort);
        String jsonBody = String.format("{\"Luns\":[{\"nqnName\":\"%s\",\"clstDev\":\"%s\",\"type\":\"nvmeof\"}]}", nqnName, device);
        String command = String.format(
                "curl -k --request POST -H 'Accept: application/json' -H 'ACCESS-TOKEN: %s' -w \"\\n#-> HTTP_CODE = <%%{http_code}>\\n\" %s --data '%s'",
                dpuAccessToken, url, jsonBody
        );
        System.out.println(command);
        return sshExecutor.executeCommand(command, DpuResponse.class);
    }

    public DpuResponse deleteDpu() throws Exception {
        throw new UnsupportedOperationException("Use deleteDpuByHost(host) instead");
    }

    public DpuResponse deleteDpuByHost(String host) throws Exception {
        String url = String.format(DPU_URL_TEMPLATE, host, dpuApiPort);
        String command = String.format("curl -k -X DELETE %s -w \"\\n#-> HTTP_CODE = <%%{http_code}>\\n\"", url);
        return sshExecutor.executeCommand(command, DpuResponse.class);
    }

    public NodeResponse getNode() throws Exception {
        String url = storadmApiBase + "/node/list";
        String command = String.format("curl --request GET -H 'Accept: application/json' -H 'ACCESS-TOKEN:%s' -w \"\\n#->HTTP_CODE=<%%{http_code}>\\n\" %s", storadmAccessToken, url);
        return sshExecutor.executeCommand(command, NodeResponse.class);
    }

}
