package com.rabbit.rabbit_java.counter.controller;

import com.rabbit.rabbit_java.counter.service.CounterService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class CounterControllerTest {

    @Mock
    private CounterService counterService;

    @InjectMocks
    private CounterController counterController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(counterController).build();
    }

    @Test
    void increment_returns200WithCount() throws Exception {
        when(counterService.increment()).thenReturn(1);

        mockMvc.perform(post("/counter/increment"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").value(1));
    }

    @Test
    void getEvents_returns200WithEventsAndTimestamp() throws Exception {
        when(counterService.getEvents()).thenReturn(List.of("event-1", "event-2"));
        when(counterService.formatNow()).thenReturn("2026-04-20 10:00:00");

        mockMvc.perform(get("/counter/events"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.events[0]").value("event-1"))
                .andExpect(jsonPath("$.timestamp").value("2026-04-20 10:00:00"));
    }
}
