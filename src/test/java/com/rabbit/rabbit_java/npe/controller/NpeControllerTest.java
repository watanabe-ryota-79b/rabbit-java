package com.rabbit.rabbit_java.npe.controller;

import com.rabbit.rabbit_java.npe.dto.NpeRequest;
import com.rabbit.rabbit_java.npe.dto.NpeResponse;
import com.rabbit.rabbit_java.npe.service.NpeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindingResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class NpeControllerTest {

    @Mock
    private NpeService npeService;

    @InjectMocks
    private NpeController npeController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(npeController).build();
    }

    private BindingResult errorBindingResult(NpeRequest target) {
        BeanPropertyBindingResult br = new BeanPropertyBindingResult(target, "npeRequest");
        br.reject("forced", "forced error");
        return br;
    }

    // ------------------------------------------------------------------ pattern1

    @Test
    void pattern1_returns200WithResult() throws Exception {
        when(npeService.obviousNpe("a"))
                .thenReturn(NpeResponse.builder().pattern("pattern1").result("ALPHA").build());

        mockMvc.perform(get("/npe/pattern1").param("key", "a"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pattern").value("pattern1"))
                .andExpect(jsonPath("$.result").value("ALPHA"));
    }

    @Test
    void pattern1_returns400OnBindingError() {
        NpeRequest request = new NpeRequest();
        ResponseEntity<NpeResponse> response =
                npeController.pattern1(request, errorBindingResult(request));
        assertThat(response.getStatusCode().value()).isEqualTo(400);
    }

    // ------------------------------------------------------------------ pattern2

    @Test
    void pattern2_returns200WithScore() throws Exception {
        when(npeService.autoboxingNpe("alice"))
                .thenReturn(NpeResponse.builder().pattern("pattern2").result("95").build());

        mockMvc.perform(get("/npe/pattern2").param("username", "alice"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result").value("95"));
    }

    @Test
    void pattern2_returns400OnBindingError() {
        NpeRequest request = new NpeRequest();
        ResponseEntity<NpeResponse> response =
                npeController.pattern2(request, errorBindingResult(request));
        assertThat(response.getStatusCode().value()).isEqualTo(400);
    }

    // ------------------------------------------------------------------ pattern3

    @Test
    void pattern3_returns200WithInnerValue() throws Exception {
        when(npeService.chainingNpe(any(NpeRequest.class)))
                .thenReturn(NpeResponse.builder().pattern("pattern3").result("hello").build());

        mockMvc.perform(get("/npe/pattern3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result").value("hello"));
    }

    @Test
    void pattern3_returns400OnBindingError() {
        NpeRequest request = new NpeRequest();
        ResponseEntity<NpeResponse> response =
                npeController.pattern3(request, errorBindingResult(request));
        assertThat(response.getStatusCode().value()).isEqualTo(400);
    }

    // ------------------------------------------------------------------ pattern4

    @Test
    void pattern4_returns200WithWord() throws Exception {
        when(npeService.optionalGetNpe("app"))
                .thenReturn(NpeResponse.builder().pattern("pattern4").result("apple").build());

        mockMvc.perform(get("/npe/pattern4").param("prefix", "app"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result").value("apple"));
    }

    @Test
    void pattern4_returns400OnBindingError() {
        NpeRequest request = new NpeRequest();
        ResponseEntity<NpeResponse> response =
                npeController.pattern4(request, errorBindingResult(request));
        assertThat(response.getStatusCode().value()).isEqualTo(400);
    }

    // ------------------------------------------------------------------ pattern5

    @Test
    void pattern5_returns200WithJoinedItems() throws Exception {
        when(npeService.nullCollectionNpe(anyList()))
                .thenReturn(NpeResponse.builder().pattern("pattern5").result("x,y,").build());

        mockMvc.perform(get("/npe/pattern5")
                        .param("items", "x", "y"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result").value("x,y,"));
    }

    @Test
    void pattern5_returns400OnBindingError() {
        NpeRequest request = new NpeRequest();
        ResponseEntity<NpeResponse> response =
                npeController.pattern5(request, errorBindingResult(request));
        assertThat(response.getStatusCode().value()).isEqualTo(400);
    }
}
