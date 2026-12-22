package com.beautysaloon.app.application.health;

import com.beautysaloon.app.domain.health.DatabaseStatus;
import com.beautysaloon.app.domain.health.HealthStatus;

public record HealthReport(HealthStatus status, DatabaseStatus database) {}
