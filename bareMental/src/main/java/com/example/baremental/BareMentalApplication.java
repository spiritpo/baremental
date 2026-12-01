package com.example.baremental;

import com.example.baremental.Service.LinuxCommandService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class                 BareMentalApplication{
    public static void main(String[] args) {
        SpringApplication.run(BareMentalApplication.class, args);
    }

}
