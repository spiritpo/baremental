package com.example.baremental.Controller;

import com.example.baremental.Entity.*;
import com.example.baremental.Service.LinuxCommandService;
import com.example.baremental.annotation.OperationLog;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/maptargets")
public class LunController {
    @Autowired
    private LinuxCommandService linuxCommandService;

    private static final ObjectMapper objectMapper = new ObjectMapper();

    @GetMapping("/list_lun")
    public LunResponse getLun() throws Exception {
        return linuxCommandService.getLun();
    }

    @PostMapping("/add_lun")
    @OperationLog(operationType = "CREATE", operationModule = "LUN管理", operationDesc = "创建LUN")
    public LunCreateResponse createLun(@RequestBody List<LunCreateRequest> lunCreateRequest) throws Exception {
        return linuxCommandService.createLun(lunCreateRequest);
    }

    @PostMapping("/info_lun")
    public LunResponse queryLun(@RequestBody List<LunQueryRequest> lunQueryRequest) throws Exception {
        String jsonBody = objectMapper.writeValueAsString(lunQueryRequest);
        System.out.println(jsonBody);
        return linuxCommandService.queryLun(lunQueryRequest);
    }

    @DeleteMapping("/delete_lun")
    @OperationLog(operationType = "DELETE", operationModule = "LUN管理", operationDesc = "删除LUN")
    public LunRemoveResponse deleteLun(@RequestBody List<LunQueryRequest> lunQueryRequest) throws Exception {
        String jsonBody = objectMapper.writeValueAsString(lunQueryRequest);
        System.out.println(jsonBody);

        // 删除LUN操作
        LunRemoveResponse response = linuxCommandService.deleteLun(lunQueryRequest);

        // 彻底删除系统盘和数据盘的卷
        for (LunQueryRequest request : lunQueryRequest) {
            if (request.getLun() != null) {
                String device = request.getLun().getClstDev();
                String lunName = request.getLun().getName();
                if (device != null && lunName != null) {
                    linuxCommandService.removeLunVolume(device, lunName);
                }
            }
        }

        return response;
    }
}
