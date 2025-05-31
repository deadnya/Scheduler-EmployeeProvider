package com.example.service.service.impl;

import com.example.service.common.exception.custom.InvalidRequestException;
import com.example.service.common.exception.custom.ServiceNotAvailableException;
import com.example.service.entity.Outbox;
import com.example.service.repository.OutboxRepository;
import com.example.service.service.KafkaTopicService;
import com.example.service.service.OutboxService;
import com.example.service.service.PollingService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ExecutionException;

/**
 * Implementation of the {@link OutboxService} interface. This class is responsible for
 * processing messages stored in the outbox, sending them to Kafka topics, and marking them
 * as processed.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class OutboxServiceImpl implements OutboxService {

    private final OutboxRepository outboxRepository;
    private final KafkaTemplate<String, Object> objectKafkaTemplate;
    private final KafkaTopicService kafkaTopicService;
    private final PollingService pollingService;

    /**
     * Sends messages from the outbox to Kafka topics on a scheduled basis. The schedule is
     * defined by the {@code services.checkpoint2.outbox.ratems} property.
     * <p>
     * This method retrieves all unprocessed outbox entities, checks if the topic exists,
     * sends the payload to the topic using the {@link KafkaTemplate}, marks the entity as
     * processed, and saves the updated entity to the database. It uses {@link PollingService} to
     * retry sending messages in case of temporary Kafka unavailability.
     * <p>
     * The method catches and logs any exceptions that occur during message sending, such as
     * {@link ServiceNotAvailableException}, {@link ExecutionException}, {@link InterruptedException},
     * and {@link InvalidRequestException}.
     */
    @Override
    @Scheduled(fixedRateString = "${services.checkpoint2.outbox.ratems}")
    @Transactional
    public void sendMessages() {
        try {
            List<Outbox> outboxEntities = outboxRepository.findByProcessedFalse();
            Set<String> availableTopics = kafkaTopicService.getAllTopics();
            for (var outboxEntity : outboxEntities) {
                if (!availableTopics.contains(outboxEntity.getTopic())) continue;

                pollingService.poll(() -> objectKafkaTemplate.send(outboxEntity.getTopic(), outboxEntity.getPayload()));
                outboxEntity.setProcessed(true);
                outboxEntity.setProcessedAt(LocalDateTime.now());
                outboxRepository.save(outboxEntity);
            }
        } catch (ServiceNotAvailableException | ExecutionException | InterruptedException | InvalidRequestException e) {
            log.warn(e.getMessage());
        }
    }
}
