package com.rabbit.rabbit_java.pack3.service;

import com.rabbit.rabbit_java.pack3.dto.Pack3Result;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class Pack3Service {

    public Pack3Result calculate(long value) {
        if (value >= 1 && value <= 10) {
            return Pack3Result.builder().result(value + 1).build();
        } else if (value > 10 && value <= 30) {
            return Pack3Result.builder().result(value + (value % 3)).build();
        } else if (value > 30 && value <= 50) {
            String uuid = UUID.randomUUID().toString();
            long count = uuid.chars().filter(c -> c == '4').count();
            return Pack3Result.builder().result(count).build();
        } else {
            return Pack3Result.builder().result(value).build();
        }
    }
}
