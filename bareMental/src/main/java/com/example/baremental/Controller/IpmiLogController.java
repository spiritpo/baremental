//package com.example.baremental.Controller;
//
//import com.example.baremental.Entity.IpmiOperationLog;
//import com.example.baremental.Entity.IpmiResponse;
//import com.example.baremental.Service.IpmiLogService;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.web.bind.annotation.*;
//
//import java.util.List;
//
//@RestController
//@RequestMapping("/ipmi/log")
//public class IpmiLogController {
//
//    @Autowired
//    private IpmiLogService ipmiLogService;
//
//    /**
//     * 根据节点ID获取操作日志
//     */
//    @GetMapping("/node/{nodeId}")
//    public IpmiResponse getLogsByNodeId(@PathVariable Integer nodeId) {
//        try {
//            List<IpmiOperationLog> logs = ipmiLogService.getLogsByNodeId(nodeId);
//            IpmiResponse response = new IpmiResponse();
//            response.setCode(200);
//            response.setMsg("成功");
//            response.setData(logs);
//            return response;
//        } catch (Exception e) {
//            IpmiResponse response = new IpmiResponse();
//            response.setCode(500);
//            response.setMsg("获取日志失败: " + e.getMessage());
//            return response;
//        }
//    }
//
//    /**
//     * 根据操作类型获取日志
//     */
//    @GetMapping("/operation/{operation}")
//    public IpmiResponse getLogsByOperation(@PathVariable String operation) {
//        try {
//            List<IpmiOperationLog> logs = ipmiLogService.getLogsByOperation(operation);
//            IpmiResponse response = new IpmiResponse();
//            response.setCode(200);
//            response.setMsg("成功");
//            response.setData(logs);
//            return response;
//        } catch (Exception e) {
//            IpmiResponse response = new IpmiResponse();
//            response.setCode(500);
//            response.setMsg("获取日志失败: " + e.getMessage());
//            return response;
//        }
//    }
//}
