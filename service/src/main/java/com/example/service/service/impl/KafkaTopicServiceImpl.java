package com.example.service.service.impl;

import com.example.service.service.KafkaTopicService;
import lombok.RequiredArgsConstructor;
import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.clients.admin.ListTopicsResult;
import org.springframework.kafka.core.KafkaAdmin;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.concurrent.ExecutionException;

/**
 * Implementation of the {@link KafkaTopicService} interface. This class provides a method to retrieve
 * all available topics from a Kafka cluster.
 */
@Service
@RequiredArgsConstructor
public class KafkaTopicServiceImpl implements KafkaTopicService {

    private final KafkaAdmin kafkaAdmin;

    /**
     * Retrieves all topics available in the Kafka cluster. This method creates an {@link AdminClient}
     * using the configuration properties provided by the {@link KafkaAdmin}, then uses the
     * {@link ListTopicsResult} to obtain a set of topic names.
     * <p>
     * The {@link AdminClient} is closed within a try-with-resources block to ensure proper resource
     * management.
     *
     * @return A {@link Set} of {@link String} representing the names of all topics in the Kafka cluster.
     * @throws ExecutionException   If the attempt to get the topic names fails.
     * @throws InterruptedException If the operation is interrupted while waiting for the topic names.
     */
    public Set<String> getAllTopics() throws ExecutionException, InterruptedException {
        try (AdminClient adminClient = AdminClient.create(kafkaAdmin.getConfigurationProperties())) {
            ListTopicsResult listTopicsResult = adminClient.listTopics();
            return listTopicsResult.names().get();
        }
    }
}
