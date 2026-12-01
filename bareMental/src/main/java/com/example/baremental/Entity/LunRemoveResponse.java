package com.example.baremental.Entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;


@Data
public class LunRemoveResponse {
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
        @JsonProperty("nodes")
        private List<NodesDTO> nodes;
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
        @JsonIgnoreProperties(ignoreUnknown = true)
        public static class ResultDTO {
            @JsonProperty("code")
            private Integer code;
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

            public String getMsg() {
                return msg;
            }

            public void setMsg(String msg) {
                this.msg = msg;
            }
        }


        @Data
        public static class NodesDTO {
            @JsonProperty("addrs")
            private Object addrs;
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

            public NodesDTO() {
            }

            public NodesDTO(Object addrs, ResultDTO result) {
                this.addrs = addrs;
                this.result = result;
            }

            public Object getAddrs() {
                return addrs;
            }

            public void setAddrs(Object addrs) {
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

        public DataDTO(LunDTO lun, List<NodesDTO> nodes, ResultDTO result) {
            this.lun = lun;
            this.nodes = nodes;
            this.result = result;
        }

        public LunDTO getLun() {
            return lun;
        }

        public void setLun(LunDTO lun) {
            this.lun = lun;
        }

        public List<NodesDTO> getNodes() {
            return nodes;
        }

        public void setNodes(List<NodesDTO> nodes) {
            this.nodes = nodes;
        }

        public ResultDTO getResult() {
            return result;
        }

        public void setResult(ResultDTO result) {
            this.result = result;
        }
    }


    public LunRemoveResponse() {
    }

    public LunRemoveResponse(Integer code, String msg, List<DataDTO> data) {
        this.code = code;
        this.msg = msg;
        this.data = data;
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

    public List<DataDTO> getData() {
        return data;
    }

    public void setData(List<DataDTO> data) {
        this.data = data;
    }
}
