# TaskFlow

### Intelligent Priority-Based Task Scheduling and Resource Management System

![Java](https://img.shields.io/badge/Java-21-ED8B00?style=flat-square&logo=openjdk&logoColor=white)
![Version](https://img.shields.io/badge/Version-0.1.0-blue?style=flat-square)
![Status](https://img.shields.io/badge/Status-In%20Development-orange?style=flat-square)
![Architecture](https://img.shields.io/badge/Architecture-Modular-00796B?style=flat-square)
![Git](https://img.shields.io/badge/Git-Version%20Control-F05032?style=flat-square&logo=git&logoColor=white)

TaskFlow is a Java-based scheduling system under development that explores
how computational workloads can be prioritized, managed and executed
efficiently under limited computing resources.

The project progressively introduces data structures, scheduling
algorithms, resource allocation, concurrent execution and distributed
computing concepts.

---

## Table of Contents

- [Overview](#overview)
- [Problem Statement](#problem-statement)
- [Current Implementation](#current-implementation)
- [Task Lifecycle](#task-lifecycle)
- [Technology Stack](#technology-stack)
- [Project Structure](#project-structure)
- [Getting Started](#getting-started)
- [Sample Output](#sample-output)
- [Engineering Concepts](#engineering-concepts)
- [Development Roadmap](#development-roadmap)
- [Author](#author)

---

## Overview

Modern computing environments frequently handle multiple workloads
competing for limited CPU, memory and execution capacity.

TaskFlow aims to provide a scheduling engine that considers task
priority, resource requirements and execution constraints when
determining which workloads should execute.

The project is inspired by scheduling concepts used in operating
systems, cloud computing platforms and distributed workload management.

### Example Workloads

| Task | Priority | CPU Cores | RAM | Duration |
|------|----------|-----------|-----|----------|
| System Recovery | CRITICAL | 1 | 512 MB | 5 sec |
| AI Model Training | HIGH | 4 | 8192 MB | 10 sec |
| Database Backup | MEDIUM | 2 | 4096 MB | 8 sec |
| Log Processing | LOW | 1 | 1024 MB | 3 sec |

These examples illustrate the workloads the planned scheduling
engine will manage.

---

## Problem Statement

Computational workloads often compete for limited resources.
Inefficient scheduling can result in:

- Increased task waiting time
- Resource underutilization
- Delayed execution of critical workloads
- Starvation of low-priority tasks
- Inconsistent task lifecycle management

TaskFlow aims to address these challenges through priority-based
scheduling, resource-aware execution and controlled task management.

---

## Current Implementation

### V0.1.0 — Task Domain Model

The current implementation establishes the foundation of the
scheduling engine using Core Java.

| Feature | Status |
|---------|--------|
| Task creation | Implemented |
| Priority representation | Implemented |
| Input validation | Implemented |
| Task lifecycle management | Implemented |
| Invalid state transition protection | Implemented |
| Lifecycle timestamp tracking | Implemented |
| Console demonstration | Implemented |
| Multiple task management | Planned |
| Priority-based scheduling | Planned |
| Resource allocation | Planned |
| Concurrent execution | Planned |

The current console demonstration performs task state transitions.
Actual workload execution and resource allocation will be introduced
in subsequent versions.

---

## Task Lifecycle

TaskFlow implements a controlled state transition model to maintain
consistency throughout a task's lifecycle.

```mermaid
stateDiagram-v2
    [*] --> PENDING

    PENDING --> QUEUED : queue()
    QUEUED --> RUNNING : start()
    RUNNING --> COMPLETED : complete()
    RUNNING --> FAILED : fail()

    PENDING --> CANCELLED : cancel()
    QUEUED --> CANCELLED : cancel()
    RUNNING --> CANCELLED : cancel()

    COMPLETED --> [*]
    FAILED --> [*]
    CANCELLED --> [*]
```

### Task States

| State | Description |
|-------|-------------|
| PENDING | Task has been created |
| QUEUED | Task is waiting for execution |
| RUNNING | Task has entered the execution state |
| COMPLETED | Task has finished successfully |
| FAILED | Task has encountered a failure |
| CANCELLED | Task has been cancelled |

Invalid state transitions are prevented using
`IllegalStateException`.

### Priority Levels

| Priority | Weight |
|----------|--------|
| CRITICAL | 4 |
| HIGH | 3 |
| MEDIUM | 2 |
| LOW | 1 |

Priority weights will be used by the scheduling engine to determine
execution preference.

---

## Technology Stack

### Currently Used

| Technology | Purpose |
|------------|---------|
| Java 21 | Target development platform |
| Java Time API | Lifecycle timestamp tracking |
| Git | Version control |
| GitHub | Source code hosting |
| VS Code | Development environment |

### Planned Technologies

| Technology | Purpose |
|------------|---------|
| Java Collections | Task storage and scheduling |
| Maven | Build and dependency management |
| JUnit | Automated testing |
| JDBC | Database connectivity |
| MySQL | Persistent task storage |
| Spring Boot | Backend REST APIs |
| ExecutorService | Concurrent task execution |
| Docker | Containerization |
| AWS | Cloud deployment |
| GitHub Actions | Continuous integration and delivery |

---

## Project Structure

```text
taskflow/
├── src/
│   └── main/
│       └── java/
│           └── com/
│               └── atharva/
│                   └── taskflow/
│                       ├── model/
│                       │   ├── Task.java
│                       │   ├── TaskPriority.java
│                       │   └── TaskStatus.java
│                       └── Main.java
├── .gitignore
└── README.md
```

### Component Responsibilities

| Component | Responsibility |
|-----------|----------------|
| Task.java | Task properties, validation and lifecycle management |
| TaskPriority.java | Priority levels and numerical weights |
| TaskStatus.java | Lifecycle states and terminal state detection |
| Main.java | Application entry point and demonstration |

---

## Getting Started

### Prerequisites

- JDK 21 or later
- Git

### Clone the Repository

```bash
git clone https://github.com/atharva-hundiwale/taskflow.git
cd taskflow
```

### Compile the Application

Run the following command from the project root.

```bash
javac --release 21 -d out -sourcepath src/main/java src/main/java/com/atharva/taskflow/Main.java
```

### Run the Application

```bash
java -cp out com.atharva.taskflow.Main
```

No external dependencies are required for the current implementation.

---

## Sample Output

```text
================================
           TASKFLOW V1
================================

Task Created:
Task{taskId=101, taskName='AI Model Training', priority=HIGH, status=PENDING, requiredCpu=4, requiredRam=8192 MB, executionTime=10000 ms}

Task Status: QUEUED
Task Status: RUNNING
Task Status: COMPLETED

Execution Details
Created At: 2026-12-20T15:30:01.460264Z
Started At: 2026-12-20T15:30:01.477257400Z
Completed At: 2026-12-20T15:30:01.477257400Z

TaskFlow demonstration finished.
```

Timestamps vary between executions. The configured execution
duration is currently stored as task metadata.

---

## Engineering Concepts

### Object-Oriented Programming

- Encapsulation
- Constructor-based initialization
- Method overriding
- Immutable task properties
- Enum-based type safety

### Defensive Programming

- Input validation
- Fail-fast exception handling
- Controlled state transitions
- Protection against repeated execution starts

### Planned Data Structures and Algorithms

| Data Structure / Algorithm | Application |
|---------------------------|-------------|
| HashMap | Efficient task lookup |
| PriorityQueue | Priority-based task selection |
| Binary Heap | Efficient queue operations |
| Comparator | Custom task ordering |
| FIFO | Scheduling baseline |
| Priority Aging | Starvation prevention |
| Shortest Job First | Scheduling performance comparison |

---

## Development Roadmap

### V1 — Core Scheduling Engine

- [x] Task domain model
- [x] Priority representation
- [x] Task lifecycle management
- [x] Input validation
- [x] Console demonstration
- [ ] HashMap-based task registry
- [ ] PriorityQueue-based scheduling
- [ ] CPU and memory allocation
- [ ] Simulated workload execution
- [ ] Priority aging
- [ ] Scheduling performance metrics
- [ ] Automated unit testing

### V2 — Persistent Storage

- [ ] MySQL database integration
- [ ] JDBC connectivity
- [ ] Task persistence
- [ ] Execution history
- [ ] Database indexing

### V3 — Backend Services

- [ ] Spring Boot integration
- [ ] REST API development
- [ ] Thread pool management
- [ ] Concurrent task execution
- [ ] API documentation
- [ ] Integration testing

### V4 — Cloud Deployment

- [ ] Docker containerization
- [ ] AWS deployment
- [ ] CI/CD pipelines
- [ ] Application monitoring
- [ ] Centralized logging

### V5 — Distributed Scheduling

- [ ] Distributed worker architecture
- [ ] Load balancing
- [ ] Worker heartbeat monitoring
- [ ] Automatic task retries
- [ ] Failure recovery
- [ ] Execution-time prediction
- [ ] Intelligent scheduling strategies

---

## Performance Evaluation

Future versions will evaluate scheduling algorithms using the
following performance metrics:

- Average waiting time
- Average turnaround time
- Task throughput
- CPU utilization
- Memory utilization
- Task completion rate
- Starvation frequency

Benchmark results will be published alongside reproducible
workload configurations and testing methodology.

---

## Author

**Atharva Hundiwale**

BE Computer Engineering | 2027

Interested in Java Backend Development, Cloud Computing,
AI Infrastructure and Distributed Systems.

[GitHub](https://github.com/atharva-hundiwale)

---

**Project Status:** Active Development