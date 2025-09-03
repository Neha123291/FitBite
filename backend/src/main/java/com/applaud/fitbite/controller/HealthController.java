package com.applaud.fitbite.controller;

import com.applaud.fitbite.config.Scheduler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.io.IOException;

@RestController
@RequestMapping("/")
public class HealthController {

    @Autowired
    private final Scheduler scheduler;

    public HealthController(Scheduler scheduler) {
        this.scheduler = scheduler;
    }

    @GetMapping("/health")
    public ResponseEntity<String> apiHealth() {
        String home = ServletUriComponentsBuilder.fromCurrentContextPath().toUriString();
        return ResponseEntity.status(HttpStatus.OK).body("I'm your endpoint "+ home);
    }

    @GetMapping("/test")
    public ResponseEntity<String> test() throws IOException {
//        this.scheduler.updateEntityOf("/RisleyDiningHall");
//        this.scheduler.updateDatabase();
        return ResponseEntity.status(HttpStatus.OK).body("okay");
    }


}

