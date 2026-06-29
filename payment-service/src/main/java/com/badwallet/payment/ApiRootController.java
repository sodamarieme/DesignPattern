package com.badwallet.payment;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class ApiRootController {

    @GetMapping("/")
    public ResponseEntity<Map<String,String>> root() {
        return ResponseEntity.ok(Map.of("status", "ok", "service", "payment-service"));
    }

    @GetMapping("/api/payment")
    public ResponseEntity<Map<String,String>> apiRoot() {
        return ResponseEntity.ok(Map.of("status", "ok", "api", "/api/payment"));
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String,String>> health() {
        return ResponseEntity.ok(Map.of("status", "UP"));
    }
}
