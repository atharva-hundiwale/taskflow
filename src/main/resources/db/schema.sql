-- ============================================
-- TaskFlow V2 - Database Schema
-- ============================================

USE taskflow;

CREATE TABLE tasks (

    -- Task identification
    task_id BIGINT NOT NULL,
    task_name VARCHAR(255) NOT NULL,

    -- Scheduling properties
    priority VARCHAR(20) COLLATE utf8mb4_0900_bin NOT NULL,
    status VARCHAR(20) COLLATE utf8mb4_0900_bin
        NOT NULL DEFAULT 'PENDING',
    queue_sequence BIGINT NULL,

    -- Resource requirements
    required_cpu INT NOT NULL,
    required_ram INT NOT NULL,
    execution_time_ms BIGINT NOT NULL,

    -- Lifecycle timestamps (UTC)
    created_at DATETIME(6) NOT NULL,
    queued_at DATETIME(6) NULL,
    started_at DATETIME(6) NULL,
    completed_at DATETIME(6) NULL,

    -- Primary key
    CONSTRAINT pk_tasks
        PRIMARY KEY (task_id),

    -- Input validation
    CONSTRAINT chk_task_id
        CHECK (task_id > 0),

    CONSTRAINT chk_task_name
        CHECK (CHAR_LENGTH(TRIM(task_name)) > 0),

    CONSTRAINT chk_required_cpu
        CHECK (required_cpu > 0),

    CONSTRAINT chk_required_ram
        CHECK (required_ram > 0),

    CONSTRAINT chk_execution_time
        CHECK (execution_time_ms > 0),

    -- Priority validation
    CONSTRAINT chk_priority
        CHECK (
            priority IN (
                'LOW',
                'MEDIUM',
                'HIGH',
                'CRITICAL'
            )
        ),

    -- Status validation
    CONSTRAINT chk_status
        CHECK (
            status IN (
                'PENDING',
                'QUEUED',
                'RUNNING',
                'COMPLETED',
                'FAILED',
                'CANCELLED'
            )
        ),

    -- Queue ordering
    CONSTRAINT uq_queue_sequence
        UNIQUE (queue_sequence),

    CONSTRAINT chk_queue_sequence
        CHECK (queue_sequence >= 0),

    -- Lifecycle consistency
    CONSTRAINT chk_task_lifecycle
        CHECK (
            (status = 'PENDING'
                AND queued_at IS NULL
                AND started_at IS NULL
                AND completed_at IS NULL)

            OR

            (status = 'QUEUED'
                AND queued_at IS NOT NULL
                AND started_at IS NULL
                AND completed_at IS NULL)

            OR

            (status = 'RUNNING'
                AND queued_at IS NOT NULL
                AND started_at IS NOT NULL
                AND completed_at IS NULL)

            OR

            (status IN ('COMPLETED', 'FAILED')
                AND queued_at IS NOT NULL
                AND started_at IS NOT NULL
                AND completed_at IS NOT NULL)

            OR

            (status = 'CANCELLED'
                AND completed_at IS NOT NULL
                AND (started_at IS NULL OR queued_at IS NOT NULL))
        ),

    CONSTRAINT chk_queue_metadata
        CHECK (
            (queued_at IS NULL AND queue_sequence IS NULL)
            OR
            (queued_at IS NOT NULL AND queue_sequence IS NOT NULL)
        ),

    -- Timestamp consistency
    CONSTRAINT chk_queue_time
        CHECK (queued_at >= created_at),

    CONSTRAINT chk_start_time
        CHECK (started_at >= queued_at),

    CONSTRAINT chk_completion_time
        CHECK (
            completed_at >= COALESCE(
                started_at, queued_at, created_at
            )
        ),

    -- Indexes
    INDEX idx_status_sequence (status, queue_sequence),
    INDEX idx_priority (priority),
    INDEX idx_created_at (created_at)

) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;