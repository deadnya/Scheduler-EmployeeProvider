package com.example.service.service;

import java.util.Set;
import java.util.concurrent.ExecutionException;

public interface KafkaTopicService {
    Set<String> getAllTopics() throws ExecutionException, InterruptedException;
}
