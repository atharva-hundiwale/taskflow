package com.atharva.taskflow.scheduler;

import com.atharva.taskflow.model.TaskPriority;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AgingPolicyTest {

    private AgingPolicy agingPolicy;

    @BeforeEach
    void setUp() {

        agingPolicy = new AgingPolicy(10000);
    }

    // Test 1: Initial priority
    @Test
    void shouldMaintainInitialPriority() {

        assertEquals(1,
                agingPolicy.calculateEffectivePriority(
                        TaskPriority.LOW, 0));
    }

    // Test 2: Before aging threshold
    @Test
    void shouldNotIncreaseBeforeThreshold() {

        assertEquals(1,
                agingPolicy.calculateEffectivePriority(
                        TaskPriority.LOW, 9999));
    }

    // Test 3: Exact aging threshold
    @Test
    void shouldIncreaseAtThreshold() {

        assertEquals(2,
                agingPolicy.calculateEffectivePriority(
                        TaskPriority.LOW, 10000));
    }

    // Test 4: Multiple aging intervals
    @Test
    void shouldIncreaseAfterMultipleIntervals() {

        assertEquals(3,
                agingPolicy.calculateEffectivePriority(
                        TaskPriority.LOW, 20000));
    }

    // Test 5: LOW reaches CRITICAL
    @Test
    void shouldPromoteLowToCritical() {

        assertEquals(4,
                agingPolicy.calculateEffectivePriority(
                        TaskPriority.LOW, 30000));
    }

    // Test 6: Maximum priority protection
    @Test
    void shouldNotExceedMaximumPriority() {

        assertEquals(4,
                agingPolicy.calculateEffectivePriority(
                        TaskPriority.LOW, 60000));
    }

    // Test 7: MEDIUM priority promotion
    @Test
    void shouldPromoteMediumPriority() {

        assertEquals(3,
                agingPolicy.calculateEffectivePriority(
                        TaskPriority.MEDIUM, 10000));
    }

    // Test 8: HIGH priority promotion
    @Test
    void shouldPromoteHighPriority() {

        assertEquals(4,
                agingPolicy.calculateEffectivePriority(
                        TaskPriority.HIGH, 10000));
    }

    // Test 9: CRITICAL remains unchanged
    @Test
    void shouldMaintainCriticalPriority() {

        assertEquals(4,
                agingPolicy.calculateEffectivePriority(
                        TaskPriority.CRITICAL, 100000));
    }

    // Test 10: Reject negative waiting time
    @Test
    void shouldRejectNegativeWaitingTime() {

        assertThrows(IllegalArgumentException.class,
                () -> agingPolicy.calculateEffectivePriority(
                        TaskPriority.LOW, -1000));
    }

    // Test 11: Reject null priority
    @Test
    void shouldRejectNullPriority() {

        assertThrows(NullPointerException.class,
                () -> agingPolicy.calculateEffectivePriority(
                        null, 10000));
    }

    // Test 12: Reject zero aging interval
    @Test
    void shouldRejectZeroAgingInterval() {

        assertThrows(IllegalArgumentException.class,
                () -> new AgingPolicy(0));
    }

    // Test 13: Reject negative aging interval
    @Test
    void shouldRejectNegativeAgingInterval() {

        assertThrows(IllegalArgumentException.class,
                () -> new AgingPolicy(-5000));
    }

    // Test 14: Custom aging interval
    @Test
    void shouldSupportCustomAgingInterval() {

        AgingPolicy customPolicy = new AgingPolicy(5000);

        assertEquals(3,
                customPolicy.calculateEffectivePriority(
                        TaskPriority.LOW, 10000));
    }

    // Test 15: Extremely large waiting time
    @Test
    void shouldHandleExtremelyLargeWaitingTime() {

        assertEquals(4,
                agingPolicy.calculateEffectivePriority(
                        TaskPriority.LOW, Long.MAX_VALUE));
    }
}