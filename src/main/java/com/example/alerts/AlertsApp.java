package com.example.alerts;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@SpringBootApplication
public class AlertsApp {
    public static void main(String[] args) {
        SpringApplication.run(AlertsApp.class, args);
    }
}

interface Subscriber {
    String getName();
    void receive(String topic, String message);
}

class StudentSubscriber implements Subscriber {
    private final String name;

    public StudentSubscriber(String name) {
        this.name = name;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public void receive(String topic, String message) {
        System.out.println("To " + name + ": [" + topic + "] " + message);
    }
}

@Component
class AlertBroker {
    private final Map<String, Map<String, Subscriber>> topics = new ConcurrentHashMap<>();

    public void subscribe(String topic, Subscriber subscriber) {
        topics.computeIfAbsent(topic, k -> new ConcurrentHashMap<>())
              .put(subscriber.getName(), subscriber);
    }

    public void unsubscribe(String topic, String studentName) {
        Map<String, Subscriber> subscribers = topics.get(topic);
        if (subscribers != null) {
            subscribers.remove(studentName);
        }
    }

    public int publish(String topic, String message) {
        Collection<Subscriber> subscribers = topics.getOrDefault(topic, Map.of()).values();
        for (Subscriber subscriber : subscribers) {
            subscriber.receive(topic, message);
        }
        return subscribers.size();
    }
}

@RestController
class AlertsController {
    private final AlertBroker broker;

    public AlertsController(AlertBroker broker) {
        this.broker = broker;
    }

    @PostMapping("/subscribe")
    public String subscribe(@RequestParam String topic, @RequestParam String student) {
        broker.subscribe(topic, new StudentSubscriber(student));
        return student + " subscribed to " + topic;
    }

    @PostMapping("/unsubscribe")
    public String unsubscribe(@RequestParam String topic, @RequestParam String student) {
        broker.unsubscribe(topic, student);
        return student + " unsubscribed from " + topic;
    }

    @PostMapping("/alerts")
    public String sendAlert(@RequestParam String topic, @RequestParam String message) {
        int delivered = broker.publish(topic, message);
        return "Delivered to " + delivered + " subscribers";
    }
}
