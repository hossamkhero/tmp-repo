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

interface Subscriber {
    String name();
    void receive(String topic, String message);
}

class Student implements Subscriber {
    private final String name;

    Student(String name) { this.name = name; }

    public String name() { return name; }

    public void receive(String topic, String message) {
        System.out.println("To " + name + ": [" + topic + "] " + message);
    }
}

class AlertBroker {
    private final Map<String, Map<String, Subscriber>> topics = new HashMap<>();

    void join(String topic, Subscriber s) {
        if (!topics.containsKey(topic)) topics.put(topic, new HashMap<>());
        topics.get(topic).put(s.name(), s);
    }

    void leave(String topic, String name) {
        Map<String, Subscriber> subs = topics.get(topic);
        if (subs != null) subs.remove(name);
    }

    int publish(String topic, String message) {
        Map<String, Subscriber> subs = topics.get(topic);
        if (subs == null) return 0;
        for (Subscriber s : subs.values()) s.receive(topic, message);
        return subs.size();
    }
}

@RestController
class AlertsController {
    private final AlertBroker broker = new AlertBroker();

    @PostMapping("/subscribe")
    public String subscribe(@RequestParam String topic, @RequestParam String student) {
        broker.join(topic, new Student(student));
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
