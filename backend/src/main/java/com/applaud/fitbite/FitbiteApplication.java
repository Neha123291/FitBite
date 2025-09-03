package com.applaud.fitbite;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class FitbiteApplication {


    public static void main(String[] args) {

        SpringApplication.run(FitbiteApplication.class, args);
    }

}
