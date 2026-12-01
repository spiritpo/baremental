package com.example.baremental.Entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;


import java.util.List;


@Data
public class NodeResponse {
    @JsonProperty("code")
    private Integer code;
    @JsonProperty("msg")
    private String msg;
    @JsonProperty("data")
    private Object data;
    @JsonProperty("name")
    private String name;

    // 新增IPMI相关信息
    @JsonProperty("ipmi_host")
    private String ipmiHost;

    @JsonProperty("ipmi_username")
    private String ipmiUsername;

    @JsonProperty("ipmi_password")
    private String ipmiPassword;

    @Data
    public static class DataDTO {
        @JsonProperty("nodes")
        private List<NodesDTO> nodes;

        @Data
        public static class NodesDTO {
            @JsonProperty("name")
            private String name;
            @JsonProperty("addrs")
            private AddrsDTO addrs;
            @JsonProperty("ipmi_host")
            private String ipmiHost;

            @JsonProperty("ipmi_username")
            private String ipmiUsername;

            @JsonProperty("ipmi_password")
            private String ipmiPassword;
            @JsonProperty("node_id")
            private Integer nodeId;

            @JsonProperty("id")
            private Integer id;

            @JsonProperty("status")
            private String status;

            @JsonProperty("ip_address")
            private String ipAddress;

            /**
             * dpu_host_IP 字段：用于前端展示“挂载到节点的 dpu host IP（卷名称）”
             */
            @JsonProperty("dpu_host_IP")
            private String dpuHostIP;

            /**
             * dpu_os_IP 字段：用于前端展示“挂载到节点的 dpu os IP（实例名称）”
             */
            @JsonProperty("dpu_os_IP")
            private String dpuOsIP;

            @Data
            public static class AddrsDTO {
                @JsonProperty("manage")
                private List<String> manage;
                @JsonProperty("map")
                private List<String> map;

                public AddrsDTO() {
                }

                public AddrsDTO(List<String> manage, List<String> map) {
                    this.manage = manage;
                    this.map = map;
                }

                public List<String> getManage() {
                    return manage;
                }

                public void setManage(List<String> manage) {
                    this.manage = manage;
                }

                public List<String> getMap() {
                    return map;
                }

                public void setMap(List<String> map) {
                    this.map = map;
                }
            }

            public NodesDTO() {
            }
            public NodesDTO(String name, AddrsDTO addrs) {
                this.name = name;
                this.addrs = addrs;
            }

            public NodesDTO(String name, AddrsDTO addrs,String ipmiHost, String ipmiUsername, String ipmiPassword) {
                this.name = name;
                this.addrs = addrs;
                this.ipmiHost = ipmiHost;
                this.ipmiUsername = ipmiUsername;
                this.ipmiPassword = ipmiPassword;
            }

            public String getName() {
                return name;
            }

            public void setName(String name) {
                this.name = name;
            }

            public AddrsDTO getAddrs() {
                return addrs;
            }

            public void setAddrs(AddrsDTO addrs) {
                this.addrs = addrs;
            }

            public String getIpmiHost() {
                return ipmiHost;
            }

            public void setIpmiHost(String ipmiHost) {
                this.ipmiHost = ipmiHost;
            }

            public String getIpmiUsername() {
                return ipmiUsername;
            }

            public void setIpmiUsername(String ipmiUsername) {
                this.ipmiUsername = ipmiUsername;
            }

            public String getIpmiPassword() {
                return ipmiPassword;
            }

            public void setIpmiPassword(String ipmiPassword) {
                this.ipmiPassword = ipmiPassword;
            }
        }

        public DataDTO() {
        }

        public DataDTO(List<NodesDTO> nodes) {
            this.nodes = nodes;
        }

        public List<NodesDTO> getNodes() {
            return nodes;
        }

        public void setNodes(List<NodesDTO> nodes) {
            this.nodes = nodes;
        }
    }

    public NodeResponse() {
    }

    public NodeResponse(Integer code, String msg, Object data) {
        this.code = code;
        this.msg = msg;
        this.data = data;
    }

    public static NodeResponse success(String msg) {
        return new NodeResponse(200, msg, null);
    }

    public static NodeResponse success(Object data) {
        return new NodeResponse(200, "success", data);
    }

    public static NodeResponse error(String msg) {
        return new NodeResponse(500, msg, null);
    }

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public Object getData() {
        return data;
    }

    public void setData(Object data) {
        this.data = data;
    }
}
