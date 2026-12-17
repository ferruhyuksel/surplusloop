package com.surplusloop;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class SurplusLoopApplication {
    public static void main(String[] args) {
        SpringApplication.run(SurplusLoopApplication.class, args);
    }
}
