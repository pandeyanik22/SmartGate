package com.society.societybackend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication




@EnableScheduling
public class SmartGateApplication {

    public static void main(String[] args) {
        SpringApplication.run(SmartGateApplication.class, args);
    }

}
