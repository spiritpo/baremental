package com.example.baremental.Entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;


@Data
public class LunCreateResponse {
    @JsonProperty("code")
    private Integer code;
    @JsonProperty("msg")
    private String msg;
    @JsonProperty("data")
    private List<DataDTO> data;


    @Data
    public static class DataDTO {
        @JsonProperty("lun")
        private LunDTO lun;
        @JsonProperty("type")
        private String type;
        @JsonProperty("nodes")
        private List<NodesDTO> nodes;
        @JsonProperty("number")
        private Integer number;
        @JsonProperty("result")
        private ResultDTO result;


        @Data
        public static class LunDTO {
            @JsonProperty("name")
            private String name;
            @JsonProperty("clstDev")
            private String clstDev;
            @JsonProperty("capacity")
            private Integer capacity;


            public LunDTO() {
            }

            public LunDTO(String name, String clstDev, Integer capacity) {
                this.name = name;
                this.clstDev = clstDev;
                this.capacity = capacity;
            }

            public String getName() {
                return name;
            }

            public void setName(String name) {
                this.name = name;
            }

            public String getClstDev() {
                return clstDev;
            }

            public void setClstDev(String clstDev) {
                this.clstDev = clstDev;
            }

            public Integer getCapacity() {
                return capacity;
            }

            public void setCapacity(Integer capacity) {
                this.capacity = capacity;
            }
        }


        @Data
        public static class ResultDTO {
            @JsonProperty("code")
            private Integer code;

            @JsonProperty("msg") // 添加 msg 字段
            private String msg;

            public ResultDTO() {
            }

            public ResultDTO(Integer code) {
                this.code = code;
            }

            public Integer getCode() {
                return code;
            }

            public void setCode(Integer code) {
                this.code = code;
            }
        }


        @Data
        public static class NodesDTO {
            @JsonProperty("name")
            private String name;
            @JsonProperty("addrs")
            private List<AddrsDTO> addrs;
            @JsonProperty("result")
            private ResultDTO result;


            @Data
            public static class ResultDTO {
                @JsonProperty("code")
                private Integer code;

                public ResultDTO() {
                }

                public ResultDTO(Integer code) {
                    this.code = code;
                }

                public Integer getCode() {
                    return code;
                }

                public void setCode(Integer code) {
                    this.code = code;
                }
            }


            @Data
            public static class AddrsDTO {
                @JsonProperty("ip")
                private String ip;
                @JsonProperty("port")
                private Integer port;

                public AddrsDTO() {
                }

                public AddrsDTO(String ip, Integer port) {
                    this.ip = ip;
                    this.port = port;
                }

                public String getIp() {
                    return ip;
                }

                public void setIp(String ip) {
                    this.ip = ip;
                }

                public Integer getPort() {
                    return port;
                }

                public void setPort(Integer port) {
                    this.port = port;
                }
            }

            public NodesDTO() {
            }

            public NodesDTO(String name, List<AddrsDTO> addrs, ResultDTO result) {
                this.name = name;
                this.addrs = addrs;
                this.result = result;
            }

            public String getName() {
                return name;
            }

            public void setName(String name) {
                this.name = name;
            }

            public List<AddrsDTO> getAddrs() {
                return addrs;
            }

            public void setAddrs(List<AddrsDTO> addrs) {
                this.addrs = addrs;
            }

            public ResultDTO getResult() {
                return result;
            }

            public void setResult(ResultDTO result) {
                this.result = result;
            }
        }

        public DataDTO() {
        }

        public DataDTO(LunDTO lun, String type, List<NodesDTO> nodes, Integer number, ResultDTO result) {
            this.lun = lun;
            this.type = type;
            this.nodes = nodes;
            this.number = number;
            this.result = result;
        }

        public LunDTO getLun() {
            return lun;
        }

        public void setLun(LunDTO lun) {
            this.lun = lun;
        }

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public List<NodesDTO> getNodes() {
            return nodes;
        }

        public void setNodes(List<NodesDTO> nodes) {
            this.nodes = nodes;
        }

        public Integer getNumber() {
            return number;
        }

        public void setNumber(Integer number) {
            this.number = number;
        }

        public ResultDTO getResult() {
            return result;
        }

        public void setResult(ResultDTO result) {
            this.result = result;
        }
    }
}
