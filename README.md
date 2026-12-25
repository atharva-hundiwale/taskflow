# TaskFlow

### Intelligent Priority-Based Task Scheduling and Resource Management System

[![TaskFlow CI](https://github.com/atharva-hundiwale/taskflow/actions/workflows/ci.yml/badge.svg)](https://github.com/atharva-hundiwale/taskflow/actions/workflows/ci.yml)
[![Latest Release](https://img.shields.io/github/v/release/atharva-hundiwale/taskflow)](https://github.com/atharva-hundiwale/taskflow/releases/latest)
![Java](https://img.shields.io/badge/Java-21-orange?logo=openjdk)
![Maven](https://img.shields.io/badge/Maven-Build-C71A36?logo=apachemaven)
![JUnit](https://img.shields.io/badge/JUnit-5-25A162?logo=junit5)
![Tests](https://img.shields.io/badge/Tests-141%20Passed-brightgreen)
![Coverage](https://img.shields.io/badge/Instruction%20Coverage-96%25-brightgreen)
![Last Commit](https://img.shields.io/github/last-commit/atharva-hundiwale/taskflow)

TaskFlow is a Java-based workload scheduling simulator that manages
computational tasks according to priority, waiting time and available
system resources.

The system implements multi-level priority scheduling, dynamic priority
aging, resource allocation, controlled task execution and performance
analytics.

TaskFlow explores scheduling concepts used in operating systems,
cloud infrastructure and distributed computing platforms.

---

## Project Highlights

- Multi-level priority scheduling with four priority levels
- Dynamic priority aging to reduce starvation
- FIFO ordering for equal effective priorities
- CPU and memory allocation simulation
- HashMap-based task registry
- Controlled task lifecycle management
- Automatic resource recovery
- Interactive command-line dashboard
- Scheduling performance analytics
- 141 automated JUnit tests
- 96% instruction coverage using JaCoCo
- Executable Maven JAR

---

## Table of Contents

- [Problem Statement](#problem-statement)
- [System Architecture](#system-architecture)
- [Technology Stack](#technology-stack)
- [Scheduling Algorithm](#scheduling-algorithm)
- [Task Lifecycle](#task-lifecycle)
- [Resource Management](#resource-management)
- [Performance Benchmarks](#performance-benchmarks)
- [Testing and Code Coverage](#testing-and-code-coverage)
- [Project Structure](#project-structure)
- [Getting Started](#getting-started)
- [Application Dashboard](#application-dashboard)
- [Performance Analytics](#performance-analytics)
- [Current Limitations](#current-limitations)
- [Development Roadmap](#development-roadmap)
- [Author](#author)

---

## Problem Statement

Computing systems frequently handle multiple workloads competing
for limited CPU and memory resources.

Inefficient scheduling can result in:

- Delayed execution of critical workloads
- Resource over-allocation
- Increased task waiting time
- Starvation of low-priority tasks
- Inconsistent task lifecycle management

TaskFlow addresses these challenges through priority-based scheduling,
resource validation and dynamic priority adjustment.

### Example Workloads

| Task | Priority | CPU Cores | RAM | Duration |
|---|---|---:|---:|---:|
| Emergency Recovery | CRITICAL | 1 | 1024 MB | 1 sec |
| AI Model Training | HIGH | 4 | 8192 MB | 5 sec |
| Image Processing | HIGH | 2 | 2048 MB | 2 sec |
| Database Backup | MEDIUM | 2 | 4096 MB | 3 sec |
| Log Cleanup | LOW | 1 | 512 MB | 1 sec |

---

## System Architecture

![TaskFlow System Architecture](docs/images/taskflow-architecture.svg)

### Component Responsibilities

| Component | Responsibility |
|---|---|
| Main | Application initialization and dependency wiring |
| ConsoleDashboard | User interaction and input handling |
| Task | Task properties, validation and lifecycle |
| TaskManager | Registration, lookup and cancellation |
| TaskScheduler | Priority-based task selection |
| AgingPolicy | Dynamic priority calculation |
| ResourceManager | CPU and memory allocation |
| ExecutionEngine | Execution coordination and resource recovery |
| PerformanceAnalytics | Scheduling metrics and reporting |

---

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 21 | Core application development |
| Java Collections Framework | Task storage and scheduling |
| Java Time API | Lifecycle timestamps |
| Maven | Build and dependency management |
| JUnit 5 | Automated testing |
| JaCoCo | Code coverage analysis |
| Git | Version control |
| GitHub | Source code hosting |
| Mermaid | Architecture visualization |

---

## Scheduling Algorithm

TaskFlow implements a multi-level priority scheduling algorithm
with dynamic priority aging.

### Priority Levels

| Priority | Weight |
|---|---:|
| CRITICAL | 4 |
| HIGH | 3 |
| MEDIUM | 2 |
| LOW | 1 |

### Data Structures

| Data Structure | Application |
|---|---|
| HashMap | Task registration and lookup |
| EnumMap | Mapping priority levels to queues |
| ArrayDeque | FIFO queue management |
| PriorityQueue | Sorted scheduling dashboard snapshots |
| Java Records | Scheduling metadata |
| Comparator | Ordering by effective priority and submission sequence |

### Scheduling Strategy

1. A submitted task enters its original priority queue.
2. The scheduler examines the first valid task from each queue.
3. Effective priorities are calculated using waiting time.
4. The task with the highest effective priority is selected.
5. Equal effective priorities are resolved by submission order.
6. Required CPU and memory resources are reserved.
7. The task executes and releases its resources.

### Dynamic Priority Aging

Priority aging increases the effective priority of tasks that
have waited for extended periods.

The default aging interval is 10 seconds.

```text
Effective Priority =
min(4, Original Priority + floor(Waiting Time / Aging Interval))
```

Example for a LOW priority task:

| Waiting Time | Effective Priority |
|---|---:|
| 0 seconds | 1 |
| 10 seconds | 2 |
| 20 seconds | 3 |
| 30 seconds | 4 |
| 60 seconds | 4 |

The original priority remains unchanged.

When multiple tasks reach the same effective priority,
the earliest submitted task is selected.

### Time Complexity

| Operation | Complexity |
|---|---|
| Task lookup | O(1) average |
| Task registration | O(1) average |
| Queue insertion | O(1) amortized |
| Next task selection | O(1) amortized |
| Next task retrieval | O(1) amortized |
| Drain scheduling queues | O(n) amortized |
| Count waiting tasks | O(n) |
| Display sorted queue | O(n log n) |

These scheduling complexities assume four fixed priority levels,
uniform aging and lazy removal of cancelled tasks.

---

## Task Lifecycle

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

| State | Description |
|---|---|
| PENDING | Task has been created |
| QUEUED | Task is waiting for execution |
| RUNNING | Task is executing |
| COMPLETED | Task finished successfully |
| FAILED | Task execution failed |
| CANCELLED | Task was cancelled |

Invalid lifecycle transitions are prevented using
`IllegalStateException`.

---

## Resource Management

TaskFlow simulates a server with the following default capacity.

| Resource | Capacity |
|---|---:|
| CPU | 8 cores |
| RAM | 16384 MB |

### Resource Allocation Example

A task requires 4 CPU cores and 8192 MB RAM.

| Resource | Before | During | After |
|---|---:|---:|---:|
| Available CPU | 8 | 4 | 8 |
| Available RAM | 16384 MB | 8192 MB | 16384 MB |
| CPU Utilization | 0% | 50% | 0% |
| RAM Utilization | 0% | 50% | 0% |

### Resource Safety

- Rejects tasks exceeding maximum capacity.
- Prevents duplicate resource allocation.
- Validates allocation ownership.
- Prevents invalid resource release.
- Restores resources through a finally block.
- Handles interrupted task execution.

---

## Performance Benchmarks

### Scheduler Optimization

The initial scheduler rebuilt a PriorityQueue whenever effective
priorities were recalculated.

This introduced repeated processing of every waiting task during
each scheduling decision.

The optimized implementation uses an EnumMap containing four
ArrayDeque instances and compares only their valid head entries.

### Preliminary Benchmark Results

| Tasks | Original Scheduler | Optimized Scheduler | Speedup |
|---:|---:|---:|---:|
| 100 | 0.714 ms | 0.287 ms | 2.49x |
| 500 | 15.800 ms | 1.122 ms | 14.08x |
| 1,000 | 19.972 ms | 0.633 ms | 31.55x |
| 5,000 | 305.739 ms | 2.694 ms | 113.49x |

### Benchmark Environment

- Java 21
- Windows 11
- Single JVM
- Balanced priority distribution
- Scheduler retrieval operations only
- JVM warm-up before measurement

The benchmark excludes task creation, submission and simulated
workload execution.

Results represent preliminary individual measurements on a local
development machine. JVM optimization, garbage collection and
hardware conditions may influence timings.

### Run the Benchmark

After compiling the test sources, run the following command
on Windows.

```powershell
java -cp "target/classes;target/test-classes" com.atharva.taskflow.benchmark.SchedulerBenchmark
```

---

## Testing and Code Coverage

TaskFlow uses JUnit 5 for automated testing and JaCoCo for
code coverage analysis.

### Test Results

| Test Suite | Tests |
|---|---:|
| TaskTest | 20 |
| TaskManagerTest | 16 |
| TaskSchedulerTest | 16 |
| AgingPolicyTest | 15 |
| ResourceManagerTest | 21 |
| ExecutionEngineTest | 12 |
| PerformanceAnalyticsTest | 16 |
| ConsoleDashboardTest | 25 |
| **Total** | **141** |

| Result | Count |
|---|---:|
| Passed | 141 |
| Failed | 0 |
| Errors | 0 |
| Skipped | 0 |

### JaCoCo Coverage

| Package | Instruction Coverage | Branch Coverage |
|---|---:|---:|
| Service | 100% | 100% |
| Resource | 100% | 96% |
| Analytics | 100% | 86% |
| UI | 99% | 93% |
| Model | 96% | 83% |
| Scheduler | 95% | 84% |
| Execution | 92% | 81% |
| Application entry point | 0% | N/A |
| **Overall** | **96%** | **88%** |

The executable application entry point was manually verified
through JAR startup and shutdown.

### Run Tests

```bash
mvn test
```

### Generate Coverage Report

```bash
mvn clean verify
```

Open the generated report.

```text
target/site/jacoco/index.html
```

---

## Project Structure

```text
TaskFlow/
├── docs/
│   ├── examples/
│   └── images/
│       └── taskflow-architecture.svg
├── src/
│   ├── main/java/com/atharva/taskflow/
│   │   ├── analytics/
│   │   │   └── PerformanceAnalytics.java
│   │   ├── execution/
│   │   │   └── ExecutionEngine.java
│   │   ├── model/
│   │   │   ├── Task.java
│   │   │   ├── TaskPriority.java
│   │   │   └── TaskStatus.java
│   │   ├── resource/
│   │   │   └── ResourceManager.java
│   │   ├── scheduler/
│   │   │   ├── AgingPolicy.java
│   │   │   └── TaskScheduler.java
│   │   ├── service/
│   │   │   └── TaskManager.java
│   │   ├── ui/
│   │   │   └── ConsoleDashboard.java
│   │   └── Main.java
│   └── test/java/com/atharva/taskflow/
│       ├── analytics/
│       ├── benchmark/
│       ├── execution/
│       ├── model/
│       ├── resource/
│       ├── scheduler/
│       ├── service/
│       └── ui/
├── .gitignore
├── pom.xml
└── README.md
```

---

## Getting Started

### Prerequisites

- JDK 21
- Apache Maven
- Git

### Clone the Repository

```bash
git clone https://github.com/atharva-hundiwale/taskflow.git
cd taskflow
```

### Build and Test

```bash
mvn clean verify
```

### Run the Application

```bash
java -jar target/taskflow-1.0.0.jar
```

---

## Application Dashboard

```text
================================================
                  TASKFLOW V1
           RESOURCE MANAGEMENT SYSTEM
================================================

 CPU Available    : 8 / 8 Cores
 RAM Available    : 16384 / 16384 MB
 Registered Tasks : 0
 Waiting Tasks    : 0

================================================
  1. Submit New Task
  2. View All Tasks
  3. Search Task by ID
  4. View Next Scheduled Task
  5. Execute Next Task
  6. Execute All Tasks
  7. Cancel Task
  8. View Resource Utilization
  9. View Task Statistics
 10. View Scheduling Queue & Aging
 11. View Performance Report
  0. Exit
================================================
```

### Example Execution

```text
[RUNNING] AI Model Training
Priority: HIGH
Execution Time: 5000 ms

CPU: 4/8 available
RAM: 8192/16384 MB available

[COMPLETED] AI Model Training
[RELEASED] Resources recovered.

CPU: 8/8 available
RAM: 16384/16384 MB available
```

---

## Performance Analytics

TaskFlow calculates the following scheduling metrics.

| Metric | Calculation |
|---|---|
| Waiting Time | Start Time − Queue Time |
| Execution Time | Completion Time − Start Time |
| Turnaround Time | Completion Time − Queue Time |
| Completion Rate | Completed Tasks / Total Tasks × 100 |
| Failure Rate | Failed Tasks / Total Tasks × 100 |
| Throughput | Completed Tasks / Observation Time |

Timing averages are calculated using successfully completed tasks.

### Sample Performance Report

```text
================================================
           TASKFLOW PERFORMANCE REPORT
================================================
Total Tasks          : 3
Completed Tasks      : 3
Failed Tasks         : 0
Cancelled Tasks      : 0
------------------------------------------------
Completion Rate      : 100.00%
Failure Rate         : 0.00%
------------------------------------------------
Avg Waiting Time     : 52769.67 ms
Avg Execution Time   : 2003.00 ms
Avg Turnaround Time  : 54773.00 ms
Max Waiting Time     : 87692 ms
Min Waiting Time     : 11057 ms
Throughput           : 0.0320 tasks/sec
================================================
```

---

## Engineering Concepts

- Object-oriented programming
- Encapsulation and immutability
- Constructor dependency injection
- Separation of concerns
- Exception handling
- Defensive programming
- State transition management
- Algorithmic complexity analysis
- Resource lifecycle management
- Performance benchmarking
- Automated regression testing

---

## Current Limitations

- Task execution is sequential.
- Tasks are stored in memory.
- CPU and RAM allocation are simulated.
- Workload execution uses Thread.sleep().
- The console cannot accept commands during execution.
- Application data is cleared after shutdown.
- The scheduler operates within a single JVM.

---

## Development Roadmap

### V1 — Core Scheduling Engine

- [x] Task domain model
- [x] Priority-based scheduling
- [x] Multi-level FIFO queues
- [x] Dynamic priority aging
- [x] Resource allocation and recovery
- [x] Task execution simulation
- [x] Interactive console dashboard
- [x] Performance analytics
- [x] Scheduler optimization
- [x] Performance benchmarking
- [x] Automated testing
- [x] Code coverage analysis
- [x] Executable JAR packaging

### V2 — Persistent Storage

- [ ] JDBC integration
- [ ] MySQL database
- [ ] Repository pattern
- [ ] Task persistence
- [ ] Execution history
- [ ] Database indexing
- [ ] Transaction management

### V3 — Backend Services

- [ ] Spring Boot integration
- [ ] REST API development
- [ ] Concurrent execution
- [ ] ExecutorService
- [ ] Thread-safe resource management
- [ ] API documentation
- [ ] Integration testing

### V4 — Cloud Infrastructure

- [ ] Docker containerization
- [ ] AWS deployment
- [ ] Automated deployment
- [ ] Application monitoring
- [ ] Centralized logging

### V5 — Distributed and Intelligent Scheduling

- [ ] Distributed worker architecture
- [ ] Load balancing
- [ ] Worker heartbeat monitoring
- [ ] Automatic task retries
- [ ] Failure recovery
- [ ] Execution time prediction
- [ ] Adaptive scheduling strategies
- [ ] Distributed resource management

---

## Author

**Atharva Hundiwale**

BE Computer Engineering | Class of 2027

Interested in Java Backend Development, Cloud Computing,
AI Infrastructure and Distributed Systems.

[GitHub](https://github.com/atharva-hundiwale)