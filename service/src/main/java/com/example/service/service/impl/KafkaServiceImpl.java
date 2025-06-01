package com.example.service.service.impl;

import com.example.service.service.KafkaService;
import com.example.service.entity.Outbox;
import com.example.service.repository.OutboxRepository;
import com.example.service.service.UUIDService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 • Implementation of the {@link KafkaService} interface. This class is responsible for
 • sending messages to Kafka topics by persisting them in an outbox table.
 */
@Service
@RequiredArgsConstructor
public class KafkaServiceImpl implements KafkaService {

    private final OutboxRepository outboxRepository;
    private final ObjectMapper objectMapper;
    private final UUIDService uuidService;

    /**
     * Sends a message to a Kafka topic by persisting it in the outbox. The message is serialized
     * to a JSON payload using the {@link ObjectMapper}, and an {@link Outbox} entity is created
     * and saved to the database.
     * <p>
     * This method uses a transactional context to ensure that the message is persisted in the
     * outbox atomically.
     *
     * @param topic  The Kafka topic to send the message to.
     * @param object The object to send as the message payload.
     */
    @Override
    @Transactional
    public void send(String topic, Object object) {
        JsonNode payload = objectMapper.valueToTree(object);
        Outbox outboxEntity = new Outbox();
        outboxEntity.setId(uuidService.getRandomUUID());
        outboxEntity.setTopic(topic);
        outboxEntity.setPayload(payload);
        outboxRepository.save(outboxEntity);
    }
}