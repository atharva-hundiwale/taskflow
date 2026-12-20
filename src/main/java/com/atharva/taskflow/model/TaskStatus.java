package com.atharva.taskflow.model;

public enum TaskStatus {

    PENDING,
    QUEUED,
    RUNNING,
    COMPLETED,
    FAILED,
    CANCELLED;

    public boolean isTerminal() {
        return this == COMPLETED ||
               this == FAILED ||
               this == CANCELLED;
    }
}