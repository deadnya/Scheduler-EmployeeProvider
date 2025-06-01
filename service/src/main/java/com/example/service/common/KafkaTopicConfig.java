package com.example.service.common;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

/**
 * Configuration of kafka topics
 */
@Configuration
public class KafkaTopicConfig {

    @Value("${app.kafka.topics.employee.name}")
    private String employeeTopicName;

    @Bean
    public NewTopic employeeTopic() {
        return TopicBuilder.name(employeeTopicName).partitions(1).replicas(1).build();
    }
}