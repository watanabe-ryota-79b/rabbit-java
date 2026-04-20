package com.rabbit.rabbit_java.counter.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CounterServiceTest {

    private CounterService counterService;

    @BeforeEach
    void setUp() {
        counterService = new CounterService();
    }

    @Test
    void increment_returnsOneOnFirstCall() {
        int result = counterService.increment();
        assertThat(result).isEqualTo(1);
    }

    @Test
    void increment_incrementsSequentially() {
        counterService.increment();
        int result = counterService.increment();
        assertThat(result).isEqualTo(2);
    }

    @Test
    void logEvent_addsToEventLog() {
        counterService.logEvent("test-event");
        assertThat(counterService.getEvents()).containsExactly("test-event");
    }

    @Test
    void getEvents_returnsAllLoggedEvents() {
        counterService.logEvent("event-1");
        counterService.logEvent("event-2");
        assertThat(counterService.getEvents()).containsExactly("event-1", "event-2");
    }

    @Test
    void formatNow_returnsNonNullString() {
        String result = counterService.formatNow();
        assertThat(result).isNotNull();
    }
}
