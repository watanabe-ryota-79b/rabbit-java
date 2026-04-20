package com.rabbit.rabbit_java.counter.dto;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class CounterResponse {
    private int count;
    private List<String> events;
    private String timestamp;
}
