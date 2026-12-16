package com.example.alerts;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@SpringBootApplication
public class AlertsApp {
    public static void main(String[] args) {
        SpringApplication.run(AlertsApp.class, args);
    }
}

class AlertBroker {
    private final Map<String, Set<String>> topics = new HashMap<>();

    void join(String topic, String student) {
        if (!topics.containsKey(topic)) topics.put(topic, new HashSet<>());
        topics.get(topic).add(student);
    }

    void leave(String topic, String student) {
        Set<String> subs = topics.get(topic);
        if (subs != null) subs.remove(student);
    }

    int publish(String topic, String message) {
        Set<String> subs = topics.get(topic);
        if (subs == null) return 0;
        for (String student : subs) {
            System.out.println("To " + student + ": [" + topic + "] " + message);
        }
        return subs.size();
    }
}

@RestController
class AlertsController {
    private final AlertBroker broker = new AlertBroker();

    @PostMapping("/subscribe")
    public String subscribe(@RequestParam String topic, @RequestParam String student) {
        broker.join(topic, student);
        return student + " joined " + topic;
    }

    @PostMapping("/unsubscribe")
    public String unsubscribe(@RequestParam String topic, @RequestParam String student) {
        broker.leave(topic, student);
        return student + " left " + topic;
    }

    @PostMapping("/alerts")
    public String sendAlert(@RequestParam String topic, @RequestParam String message) {
        int delivered = broker.publish(topic, message);
        return "Delivered to " + delivered + " subscribers";
    }
}
