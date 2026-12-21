package com.beautysaloon.app.health;

import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthController {

    private final DatabaseHealthQuery databaseHealthQuery;

    public HealthController(DatabaseHealthQuery databaseHealthQuery) {
        this.databaseHealthQuery = databaseHealthQuery;
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        boolean databaseUp = databaseHealthQuery.isDatabaseAvailable();
        return Map.of(
                "status", databaseUp ? "ok" : "degraded",
                "database", databaseUp ? "up" : "down");
    }
}
