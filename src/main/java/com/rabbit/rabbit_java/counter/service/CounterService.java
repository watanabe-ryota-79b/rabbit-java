package com.rabbit.rabbit_java.counter.service;

import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
public class CounterService {

    private int hitCount = 0;

    private final List<String> eventLog = new ArrayList<>();

    private final SimpleDateFormat dateFormatter =
            new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    public int increment() {
        return ++hitCount;
    }

    public void logEvent(String label) {
        eventLog.add(label);
    }

    public List<String> getEvents() {
        return eventLog;
    }

    public String formatNow() {
        return dateFormatter.format(new Date());
    }
}
