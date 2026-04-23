package com.rabbit.rabbit_java.npe.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class NpeRequest {

    private String key;
    private String username;
    private String prefix;
    private List<String> items;
    private Inner inner;

    @Getter
    @Setter
    public static class Inner {
        private String value;
    }
}
