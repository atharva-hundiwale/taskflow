package com.atharva.taskflow.resource;

import com.atharva.taskflow.model.Task;
import com.atharva.taskflow.model.TaskPriority;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ResourceManagerTest {

        private ResourceManager resources;

        private Task taskA;
        private Task taskB;
        private Task taskC;

        @BeforeEach
        void setUp() {

                resources = new ResourceManager(8, 16384);

                taskA = new Task(
                                101, "AI Training",
                                TaskPriority.HIGH, 4, 8192, 5000);

                taskB = new Task(
                                102, "Database Backup",
                                TaskPriority.MEDIUM, 2, 4096, 3000);

                taskC = new Task(
                                103, "Image Processing",
                                TaskPriority.HIGH, 4, 2048, 2000);
        }

        // Test 1: Initial resource capacity
        @Test
        void shouldInitializeResourcesCorrectly() {

                assertEquals(8, resources.getTotalCpu());
                assertEquals(16384, resources.getTotalRam());

                assertEquals(8, resources.getAvailableCpu());
                assertEquals(16384, resources.getAvailableRam());

                assertEquals(0, resources.getAllocatedTaskCount());
        }

        // Test 2: Reject invalid CPU capacity
        @Test
        void shouldRejectInvalidCpuCapacity() {

                assertThrows(IllegalArgumentException.class,
                                () -> new ResourceManager(0, 16384));
        }

        // Test 3: Reject invalid RAM capacity
        @Test
        void shouldRejectInvalidRamCapacity() {

                assertThrows(IllegalArgumentException.class,
                                () -> new ResourceManager(8, -1024));
        }

        // Test 4: Check maximum capacity
        @Test
        void shouldAllowTaskWithinCapacity() {

                assertTrue(resources.canEverRun(taskA));
        }

        // Test 5: Reject excessive CPU requirement
        @Test
        void shouldRejectExcessiveCpuRequirement() {

                Task largeTask = new Task(
                                104, "Large Training",
                                TaskPriority.HIGH, 16, 8192, 5000);

                assertFalse(resources.canEverRun(largeTask));

                assertThrows(IllegalArgumentException.class,
                                () -> resources.allocate(largeTask));
        }

        // Test 6: Reject excessive RAM requirement
        @Test
        void shouldRejectExcessiveRamRequirement() {

                Task largeTask = new Task(
                                105, "Memory Intensive Task",
                                TaskPriority.HIGH, 4, 32768, 5000);

                assertFalse(resources.canEverRun(largeTask));

                assertThrows(IllegalArgumentException.class,
                                () -> resources.allocate(largeTask));
        }

        // Test 7: Successful allocation
        @Test
        void shouldAllocateResourcesSuccessfully() {

                assertTrue(resources.allocate(taskA));

                assertEquals(4, resources.getAvailableCpu());
                assertEquals(8192, resources.getAvailableRam());

                assertTrue(resources.isAllocated(101));
        }

        // Test 8: Multiple allocations
        @Test
        void shouldAllocateMultipleTasks() {

                resources.allocate(taskA);
                resources.allocate(taskB);

                assertEquals(2, resources.getAvailableCpu());
                assertEquals(4096, resources.getAvailableRam());

                assertEquals(2, resources.getAllocatedTaskCount());
        }

        // Test 9: Insufficient available CPU
        @Test
        void shouldRejectInsufficientAvailableCpu() {

                resources.allocate(taskA);
                resources.allocate(taskB);

                assertFalse(resources.canAllocate(taskC));
                assertFalse(resources.allocate(taskC));

                assertEquals(2, resources.getAvailableCpu());
                assertEquals(4096, resources.getAvailableRam());
                assertEquals(2, resources.getAllocatedTaskCount());
        }

        // Test 10: Insufficient available RAM
        @Test
        void shouldRejectInsufficientAvailableRam() {

                resources.allocate(taskA);

                Task memoryTask = new Task(
                                106, "Memory Task",
                                TaskPriority.HIGH, 2, 12288, 2000);

                assertTrue(resources.canEverRun(memoryTask));

                assertFalse(resources.canAllocate(memoryTask));
                assertFalse(resources.allocate(memoryTask));

                assertEquals(4, resources.getAvailableCpu());
                assertEquals(8192, resources.getAvailableRam());
        }

        // Test 11: Prevent double allocation
        @Test
        void shouldPreventDoubleAllocation() {

                resources.allocate(taskA);

                assertThrows(IllegalStateException.class,
                                () -> resources.allocate(taskA));

                assertEquals(4, resources.getAvailableCpu());
                assertEquals(8192, resources.getAvailableRam());
        }

        // Test 12: Successful resource release
        @Test
        void shouldReleaseResourcesSuccessfully() {

                resources.allocate(taskA);

                resources.release(taskA);

                assertEquals(8, resources.getAvailableCpu());
                assertEquals(16384, resources.getAvailableRam());

                assertFalse(resources.isAllocated(101));
        }

        // Test 13: Prevent double release
        @Test
        void shouldPreventDoubleRelease() {

                resources.allocate(taskA);
                resources.release(taskA);

                assertThrows(IllegalStateException.class,
                                () -> resources.release(taskA));

                assertEquals(8, resources.getAvailableCpu());
                assertEquals(16384, resources.getAvailableRam());
        }

        // Test 14: Reject release without allocation
        @Test
        void shouldRejectUnallocatedTaskRelease() {

                assertThrows(IllegalStateException.class,
                                () -> resources.release(taskA));
        }

        // Test 15: CPU utilization
        @Test
        void shouldCalculateCpuUtilization() {

                resources.allocate(taskA);

                assertEquals(
                                50.0,
                                resources.getCpuUtilization(),
                                0.001);
        }

        // Test 16: RAM utilization
        @Test
        void shouldCalculateRamUtilization() {

                resources.allocate(taskA);
                resources.allocate(taskB);

                assertEquals(
                                75.0,
                                resources.getRamUtilization(),
                                0.001);
        }

        // Test 17: Exact resource capacity
        @Test
        void shouldAllowFullResourceAllocation() {

                Task fullTask = new Task(
                                107, "Full Capacity Task",
                                TaskPriority.CRITICAL,
                                8, 16384, 3000);

                assertTrue(resources.allocate(fullTask));

                assertEquals(0, resources.getAvailableCpu());
                assertEquals(0, resources.getAvailableRam());

                assertEquals(100.0,
                                resources.getCpuUtilization(), 0.001);

                assertEquals(100.0,
                                resources.getRamUtilization(), 0.001);
        }

        // Test 18: Reject null task
        @Test
        void shouldRejectNullTask() {

                assertThrows(IllegalArgumentException.class,
                                () -> resources.allocate(null));

                assertThrows(IllegalArgumentException.class,
                                () -> resources.release(null));
        }

        // Test 19: Retry after resource release
        @Test
        void shouldAllocateAfterResourcesBecomeAvailable() {

                resources.allocate(taskA);
                resources.allocate(taskB);

                assertFalse(resources.allocate(taskC));

                resources.release(taskA);

                assertTrue(resources.allocate(taskC));

                assertEquals(2, resources.getAvailableCpu());
                assertEquals(10240, resources.getAvailableRam());
        }

        // Test 20: Complete resource recovery
        @Test
        void shouldRecoverAllResources() {

                resources.allocate(taskA);
                resources.allocate(taskB);

                resources.release(taskA);
                resources.release(taskB);

                assertEquals(resources.getTotalCpu(),
                                resources.getAvailableCpu());

                assertEquals(resources.getTotalRam(),
                                resources.getAvailableRam());

                assertEquals(0, resources.getAllocatedTaskCount());

                assertEquals(0.0,
                                resources.getCpuUtilization(), 0.001);

                assertEquals(0.0,
                                resources.getRamUtilization(), 0.001);
        }

        @Test
        void shouldRejectReleaseByDifferentTaskWithSameId() {

                Task anotherTask = new Task(
                                taskA.getTaskId(),
                                "Another Task",
                                TaskPriority.LOW,
                                1,
                                512,
                                1000);

                // Allocate resources to the original task
                assertTrue(resources.allocate(taskA));

                // Reject release by a different object
                assertThrows(
                                IllegalStateException.class,
                                () -> resources.release(anotherTask));

                // Original allocation must remain intact
                assertTrue(resources.isAllocated(taskA.getTaskId()));
                assertEquals(1, resources.getAllocatedTaskCount());
                assertEquals(4, resources.getAvailableCpu());
                assertEquals(8192, resources.getAvailableRam());

                // Original owner can release resources
                resources.release(taskA);

                // Verify complete resource recovery
                assertEquals(0, resources.getAllocatedTaskCount());
                assertEquals(8, resources.getAvailableCpu());
                assertEquals(16384, resources.getAvailableRam());
        }
}