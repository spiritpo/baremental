package com.example.baremental.Entity;

import com.example.baremental.Deserializer.DataDeserializer;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.google.gson.annotations.SerializedName;
import lombok.Data;

import java.util.Collections;
import java.util.Date;

@Data
public class DpuResponse {
    private int code;
    private String msg;
    @JsonDeserialize(using = DataDeserializer.class)
    private Data data;


    public DpuResponse() {
    }

    public DpuResponse(int code, String msg, Data data) {
        this.code = code;
        this.msg = msg;
        this.data = data;
    }

    // getters and setters

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public Data getData() {
        return data;
    }

    public void setData(Data data) {
        this.data = data;
    }

    public static class Data {
        private String id;
        private String ip;
        private int status;
        private Descriptive descriptive;
        private int healthy;
        private String healthyDescr;
        @JsonFormat(
                shape = JsonFormat.Shape.STRING,
                pattern = "yyyy-MM-dd HH:mm:ss",
                timezone = "Asia/Shanghai"
        )
        private Date timestamp;



        public static class Descriptive {
            // 使用空集合作为默认值（根据JSON结构，这些字段通常是数组）
            @JsonProperty("NvmeCtrls")
            private Object NvmeCtrls = Collections.emptyList();
            @JsonProperty("BfNvmeSnapCtrls")
            private Object BfNvmeSnapCtrls = Collections.emptyList();

            public Descriptive() {
                // 无参构造保留默认值
            }

            public Descriptive(Object NvmeCtrls, Object BfNvmeSnapCtrls) {
                // 有参构造允许覆盖默认值
                this.NvmeCtrls = NvmeCtrls != null ? NvmeCtrls : Collections.emptyList();
                this.BfNvmeSnapCtrls = BfNvmeSnapCtrls != null ? BfNvmeSnapCtrls : Collections.emptyList();
            }

            // getters and setters
            public Object getNvmeCtrls() {
                return NvmeCtrls;
            }

            public void setNvmeCtrls(Object NvmeCtrls) {
                // setter 添加空值保护
                this.NvmeCtrls = NvmeCtrls != null ? NvmeCtrls : Collections.emptyList();
            }

            public Object getBfNvmeSnapCtrls() {
                return BfNvmeSnapCtrls;
            }

            public void setBfNvmeSnapCtrls(Object BfNvmeSnapCtrls) {
                // setter 添加空值保护
                this.BfNvmeSnapCtrls = BfNvmeSnapCtrls != null ? BfNvmeSnapCtrls : Collections.emptyList();
            }
        }


        public Data() {
        }

        public Data(String id, String ip, int status, Descriptive descriptive, int healthy, String healthyDescr, Date timestamp) {
            this.id = id;
            this.ip = ip;
            this.status = status;
            this.descriptive = descriptive;
            this.healthy = healthy;
            this.healthyDescr = healthyDescr;
            this.timestamp = timestamp;
        }

        // getters and setters

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public String getIp() {
            return ip;
        }

        public void setIp(String ip) {
            this.ip = ip;
        }

        public int getStatus() {
            return status;
        }

        public void setStatus(int status) {
            this.status = status;
        }

        public Descriptive getDescriptive() {
            return descriptive;
        }

        public void setDescriptive(Descriptive descriptive) {
            this.descriptive = descriptive;
        }

        public int getHealthy() {
            return healthy;
        }

        public void setHealthy(int healthy) {
            this.healthy = healthy;
        }

        public String getHealthyDescr() {
            return healthyDescr;
        }

        public void setHealthyDescr(String healthyDescr) {
            this.healthyDescr = healthyDescr;
        }

        public Date getTimestamp() {
            return timestamp;
        }

        public void setTimestamp(Date timestamp) {
            this.timestamp = timestamp;
        }
    }
    
    
}