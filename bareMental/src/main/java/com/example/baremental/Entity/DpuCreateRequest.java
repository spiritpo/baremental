package com.example.baremental.Entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
public class DpuCreateRequest {

    @JsonProperty("Luns")
    private List<LunsDTO> Luns;

    public static class LunsDTO {
        @JsonProperty("nqnName")
        private String nqnName;
        @JsonProperty("clstDev")
        private String clstDev;
        @JsonProperty("type")
        private String type;
        @JsonProperty("addrs")
        private List<AddrsDTO> addrs;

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

        public LunsDTO() {
        }

        public LunsDTO(String nqnName, String clstDev, String type, List<AddrsDTO> addrs) {
            this.nqnName = nqnName;
            this.clstDev = clstDev;
            this.type = type;
            this.addrs = addrs;
        }

        public String getNqnName() {
            return nqnName;
        }

        public void setNqnName(String nqnName) {
            this.nqnName = nqnName;
        }

        public String getClstDev() {
            return clstDev;
        }

        public void setClstDev(String clstDev) {
            this.clstDev = clstDev;
        }

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public List<AddrsDTO> getAddrs() {
            return addrs;
        }

        public void setAddrs(List<AddrsDTO> addrs) {
            this.addrs = addrs;
        }
    }

    public DpuCreateRequest() {
    }

    public DpuCreateRequest(List<LunsDTO> luns) {
        Luns = luns;
    }

    public List<LunsDTO> getLuns() {
        return Luns;
    }

    public void setLuns(List<LunsDTO> luns) {
        Luns = luns;
    }
}
