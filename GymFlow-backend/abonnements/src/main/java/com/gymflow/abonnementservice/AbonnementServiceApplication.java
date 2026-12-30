package com.gymflow.abonnementservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class AbonnementServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(AbonnementServiceApplication.class, args);
    }
}
