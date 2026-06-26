package com.rabbit.rabbit_java.counter.controller;

import com.rabbit.rabbit_java.counter.dto.CounterResponse;
import com.rabbit.rabbit_java.counter.service.CounterService;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/counter")
@RequiredArgsConstructor
@Validated
public class CounterController {

    private final CounterService counterService;

    @PostMapping("/increment")
    public CounterResponse increment() {
        return CounterResponse.builder()
                .count(counterService.increment())
                .build();
    }

    @PostMapping("/events")
    public CounterResponse logEvent(@RequestParam @NotBlank String label) {
        counterService.logEvent(label);
        return CounterResponse.builder()
                .count(counterService.increment())
                .build();
    }

    @GetMapping("/events")
    public CounterResponse getEvents() {
        return CounterResponse.builder()
                .events(counterService.getEvents())
                .timestamp(counterService.formatNow())
                .build();
    }
}
