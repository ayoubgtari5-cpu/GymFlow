package com.gymflow.programmeservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class ProgrammesApplication {

    public static void main(String[] args) {
        SpringApplication.run(ProgrammesApplication.class, args);
    }

}
