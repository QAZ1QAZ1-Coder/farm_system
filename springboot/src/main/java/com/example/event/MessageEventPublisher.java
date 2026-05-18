package com.example.event;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;
import java.util.Map;

@Component
public class MessageEventPublisher {

    @Resource
    private ApplicationEventPublisher publisher;

    public void publish(String eventType, Map<String, Object> data) {
        publisher.publishEvent(new MessageEvent(this, eventType, data));
    }
}
