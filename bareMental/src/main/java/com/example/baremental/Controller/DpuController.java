package com.example.baremental.Controller;

import com.example.baremental.Entity.DpuCreateRequest;
import com.example.baremental.Entity.DpuResponse;
import com.example.baremental.Service.LinuxCommandService;
import com.example.baremental.annotation.OperationLog;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/initiator")
public class DpuController {
    @Autowired
    private LinuxCommandService linuxCommandService;

    @GetMapping("/list_dpu")
    public DpuResponse getDpu(@RequestParam(value = "host", required = false) String host) throws Exception {
        if (host == null || host.isBlank()) {
            throw new IllegalArgumentException("host 参数不能为空");
        }
        return linuxCommandService.getDpuByHost(host);
    }

    @PostMapping("/add_dpu")
    @OperationLog(operationType = "CREATE", operationModule = "DPU管理", operationDesc = "添加DPU")
    public DpuResponse createDpu(@RequestBody DpuCreateRequest dpuCreateRequest,
                                 @RequestParam(value = "host") String host) throws Exception {
        if (host == null || host.isBlank()) {
            throw new IllegalArgumentException("host 参数不能为空");
        }
        return linuxCommandService.createDpu(dpuCreateRequest, host);
    }

    @DeleteMapping("/delete_dpu")
    @OperationLog(operationType = "DELETE", operationModule = "DPU管理", operationDesc = "删除DPU")
    public DpuResponse deleteDpu(@RequestParam(value = "host") String host) throws Exception {
        if (host == null || host.isBlank()) {
            throw new IllegalArgumentException("host 参数不能为空");
        }
        return linuxCommandService.deleteDpuByHost(host);
    }
}
