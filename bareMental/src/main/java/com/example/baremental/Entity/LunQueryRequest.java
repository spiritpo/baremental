package com.example.baremental.Entity;

import com.google.gson.annotations.SerializedName;
import lombok.Data;

import java.util.List;

// 请求参数模型
@Data
public class LunQueryRequest {
    private LunIdentifier lun;



    public static class LunIdentifier {

        private String name;
        private String clstDev;

        public LunIdentifier() {
        }

        public LunIdentifier(String name, String clstDev) {
            this.name = name;
            this.clstDev = clstDev;
        }

        // getters and setters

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

    }

    public LunQueryRequest() {
    }

    public LunQueryRequest(LunIdentifier lun) {
        this.lun = lun;
    }

    public LunIdentifier getLun() {
        return lun;
    }

    public void setLun(LunIdentifier lun) {
        this.lun = lun;
    }
}


