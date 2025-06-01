package com.example.service.service;

public interface KafkaService {
    void send(String topic, Object object);
}
