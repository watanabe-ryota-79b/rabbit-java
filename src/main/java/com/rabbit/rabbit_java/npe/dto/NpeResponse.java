package com.rabbit.rabbit_java.npe.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class NpeResponse {
    private String pattern;
    private String result;
}
