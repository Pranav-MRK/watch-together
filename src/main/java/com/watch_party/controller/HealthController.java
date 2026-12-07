package com.watch_party.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/health")
public class HealthController {

    @GetMapping
    public ResponseEntity<Map<String,String>> healthCheck(){
        Map<String, String> response = Map.of(
                "status", "UP",
                "application", "WatchTogether",
                "message", "Application is running successfully"
        );
        return ResponseEntity.ok(response);
    }
}
