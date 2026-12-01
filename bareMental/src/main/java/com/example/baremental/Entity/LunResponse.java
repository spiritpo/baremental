package com.example.baremental.Entity;

import com.google.gson.annotations.SerializedName;
import lombok.Data;

import java.util.List;



// ApiResponse.java
@Data
public class LunResponse {
    private int code;
    private String msg;
    private List<NvmeofResponseItem> data;


    // Address.java
    public static class Address {
        private String ip;
        private int port;

        // getters and setters

        public String getIp() {
            return ip;
        }

        public void setIp(String ip) {
            this.ip = ip;
        }

        public int getPort() {
            return port;
        }

        public void setPort(int port) {
            this.port = port;
        }
    }

    // Node.java
    public static class Node {
        private String name;
        private List<Address> addrs;

        // getters and setters

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public List<Address> getAddrs() {
            return addrs;
        }

        public void setAddrs(List<Address> addrs) {
            this.addrs = addrs;
        }
    }

    // Result.java
    public static class Result {
        private int code;

        // getters and setters

        public int getCode() {
            return code;
        }

        public void setCode(int code) {
            this.code = code;
        }
    }

    // NvmeofResponseItem.java
    public static class NvmeofResponseItem {
        private Lun lun;
        private String type;
        private List<Address> addrs;
        private List<Node> nodes;
        private int number;
        private Result result;

        // getters and setters

        public Lun getLun() {
            return lun;
        }

        public void setLun(Lun lun) {
            this.lun = lun;
        }

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public List<Address> getAddrs() {
            return addrs;
        }

        public void setAddrs(List<Address> addrs) {
            this.addrs = addrs;
        }

        public List<Node> getNodes() {
            return nodes;
        }

        public void setNodes(List<Node> nodes) {
            this.nodes = nodes;
        }

        public int getNumber() {
            return number;
        }

        public void setNumber(int number) {
            this.number = number;
        }

        public Result getResult() {
            return result;
        }

        public void setResult(Result result) {
            this.result = result;
        }
    }

    // Lun.java
    public static class Lun {
        private String name;
        private String clstDev;
        private int capacity;


        public Lun() {
        }

        public Lun(String name, String clstDev, int capacity) {
            this.name = name;
            this.clstDev = clstDev;
            this.capacity = capacity;
        }

        // getters and setters
        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getclstDev() {
            return clstDev;
        }

        public void setclstDev(String clstDev) {
            this.clstDev = clstDev;
        }

        public int getCapacity() {
            return capacity;
        }

        public void setCapacity(int capacity) {
            this.capacity = capacity;
        }
    }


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

    public List<NvmeofResponseItem> getData() {
        return data;
    }

    public void setData(List<NvmeofResponseItem> data) {
        this.data = data;
    }
}
