package com.atharva.taskflow.scheduler;

import com.atharva.taskflow.model.TaskPriority;

import java.util.Objects;

public class AgingPolicy {

    // Waiting time required for one priority increase
    private final long agingIntervalMs;

    // Maximum allowed priority
    private static final int MAX_PRIORITY =
            TaskPriority.CRITICAL.getWeight();

    // Constructor
    public AgingPolicy(long agingIntervalMs) {

        if (agingIntervalMs <= 0) {
            throw new IllegalArgumentException(
                    "Aging interval must be positive");
        }

        this.agingIntervalMs = agingIntervalMs;
    }

    // Calculate effective scheduling priority
    public int calculateEffectivePriority(
            TaskPriority originalPriority,
            long waitingTimeMs) {

        Objects.requireNonNull(
                originalPriority,
                "Priority cannot be null");

        if (waitingTimeMs < 0) {
            throw new IllegalArgumentException(
                    "Waiting time cannot be negative");
        }

        int basePriority = originalPriority.getWeight();

        long priorityBoost = waitingTimeMs / agingIntervalMs;

        long allowedBoost = Math.min(
                priorityBoost,
                MAX_PRIORITY - basePriority);

        return basePriority + (int) allowedBoost;
    }

    // Return aging interval
    public long getAgingIntervalMs() {
        return agingIntervalMs;
    }
}