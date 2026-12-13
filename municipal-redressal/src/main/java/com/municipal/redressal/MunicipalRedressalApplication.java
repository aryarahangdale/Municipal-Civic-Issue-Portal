package com.municipal.redressal;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class MunicipalRedressalApplication {

    public static void main(String[] args) {
        SpringApplication.run(MunicipalRedressalApplication.class, args);
    }
}