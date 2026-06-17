package com.rabbit.rabbit_java.npe.service;

import com.rabbit.rabbit_java.npe.dto.NpeRequest;
import com.rabbit.rabbit_java.npe.dto.NpeResponse;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class NpeService {

    private static final Map<String, String> LABELS =
            Map.of("a", "alpha", "b", "beta", "c", "gamma");

    private String resolveLabel(String key) {
        return LABELS.get(key);
    }

    public NpeResponse obviousNpe(String key) {
        String label = resolveLabel(key);
        return NpeResponse.builder()
                .pattern("pattern1")
                .result(label.toUpperCase())
                .build();
    }

    private static final Map<String, Integer> SCORES =
            Map.of("alice", 95, "bob", 87, "carol", 72);

    public NpeResponse autoboxingNpe(String username) {
        int score = SCORES.get(username);
        return NpeResponse.builder()
                .pattern("pattern2")
                .result(String.valueOf(score))
                .build();
    }

    public NpeResponse chainingNpe(NpeRequest request) {
        if (request != null) {
            String value = request.getInner().getValue();
            return NpeResponse.builder()
                    .pattern("pattern3")
                    .result(value)
                    .build();
        }
        return NpeResponse.builder().pattern("pattern3").result("no-request").build();
    }

    private static final List<String> WORDS =
            List.of("apple", "apricot", "banana", "blueberry", "cherry");

    public NpeResponse optionalGetNpe(String prefix) {
        Optional<String> found = WORDS.stream()
                .filter(w -> w.startsWith(prefix))
                .findFirst();
        String word = found.get();
        return NpeResponse.builder()
                .pattern("pattern4")
                .result(word)
                .build();
    }

    public NpeResponse nullCollectionNpe(List<String> items) {
        StringBuilder sb = new StringBuilder();
        for (String item : items) {
            sb.append(item).append(",");
        }
        return NpeResponse.builder()
                .pattern("pattern5")
                .result(sb.toString())
                .build();
    }
}
