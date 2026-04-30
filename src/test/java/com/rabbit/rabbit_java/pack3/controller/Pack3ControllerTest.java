package com.rabbit.rabbit_java.pack3.controller;

import com.rabbit.rabbit_java.pack3.dto.Pack3Result;
import com.rabbit.rabbit_java.pack3.service.Pack3Service;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class Pack3ControllerTest {

    @Mock
    private Pack3Service pack3Service;

    @InjectMocks
    private Pack3Controller pack3Controller;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(pack3Controller).build();
    }

    @Test
    void calculate_returns200WithResult_for_range1to10() throws Exception {
        when(pack3Service.calculate(5)).thenReturn(
                Pack3Result.builder().result(6).build()
        );

        mockMvc.perform(get("/pack3").param("value", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result").value(6));
    }

    @Test
    void calculate_returns200WithResult_for_range11to30() throws Exception {
        when(pack3Service.calculate(15)).thenReturn(
                Pack3Result.builder().result(15).build()
        );

        mockMvc.perform(get("/pack3").param("value", "15"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result").value(15));
    }

    @Test
    void calculate_returns200WithResult_for_range31to50() throws Exception {
        when(pack3Service.calculate(40)).thenReturn(
                Pack3Result.builder().result(2).build()
        );

        mockMvc.perform(get("/pack3").param("value", "40"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result").value(2));
    }

    @Test
    void calculate_returns200WithResult_for_over50() throws Exception {
        when(pack3Service.calculate(100)).thenReturn(
                Pack3Result.builder().result(100).build()
        );

        mockMvc.perform(get("/pack3").param("value", "100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result").value(100));
    }

    @Test
    void calculate_returns400WhenValueIsNull() throws Exception {
        mockMvc.perform(get("/pack3"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void calculate_returns400WhenValueExceedsMax() throws Exception {
        mockMvc.perform(get("/pack3").param("value", "101"))
                .andExpect(status().isBadRequest());
    }
}
