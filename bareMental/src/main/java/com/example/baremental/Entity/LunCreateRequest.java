package com.example.baremental.Entity;

import com.google.gson.annotations.SerializedName;
import lombok.Data;

import java.util.List;
@Data
public class LunCreateRequest {

        private Lun lun;
        private int number;
        private String type;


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



        public Lun getLun() {
            return lun;
        }

        public void setLun(Lun lun) {
            this.lun = lun;
        }

        public int getNumber() {
            return number;
        }

        public void setNumber(int number) {
            this.number = number;
        }

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }


    public LunCreateRequest() {
    }
}
