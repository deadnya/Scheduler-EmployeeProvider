package com.example.service.service.impl;

import com.example.service.common.exception.custom.ServiceNotAvailableException;
import com.example.service.common.security.JwtAuthenticationFilter;
import com.example.service.feign.RandomUserServiceClient;
import com.example.service.mapper.RandomGenerationMapper;
import com.example.service.mapper.UserMapper;
import com.example.service.service.FetchRandomUserService;
import com.example.service.service.PollingService;
import com.example.service.service.RandomGenerationService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

/**
 * Service implementation for fetching and processing random users from an external API.
 * <p>
 * This scheduled service periodically retrieves random user data from an external service,
 * processes the response, and persists the data using various mapper and service components.
 * It handles errors gracefully and logs appropriate messages for different scenarios.
 * </p>
 *
 * <p>Key responsibilities:
 * <ul>
 *   <li>Scheduled fetching of random user data</li>
 *   <li>Polling external service with retry capabilities</li>
 *   <li>Transforming and persisting user data</li>
 *   <li>Error handling and logging</li>
 * </ul>
 * </p>
 */
@Service
@RequiredArgsConstructor
public class FetchRandomUserServiceImpl implements FetchRandomUserService {

    private final RandomUserServiceClient randomUserServiceClient;
    private final PollingService pollingService;
    private final RandomGenerationService randomGenerationService;
    private final UserMapper userMapper;
    private final RandomGenerationMapper randomGenerationMapper;

    private static final Logger logger = LoggerFactory.getLogger(FetchRandomUserServiceImpl.class);

    @Override
    @Scheduled(cron = "${app.feign.user.fetch-rate-cron}")
    public void fetchRandomUser() {
        try {
            var responseEntity = pollingService.poll(randomUserServiceClient::getRandomUsers);

            if (responseEntity.getStatusCode() == HttpStatus.OK && responseEntity.hasBody()) {
                randomGenerationService.createGeneration(
                        responseEntity.getBody().getResults()
                                .stream().map(userMapper::toUser).toList(),
                        randomGenerationMapper.toEntity(responseEntity.getBody().getInfo())
                );
            }
        } catch (ServiceNotAvailableException e) {
            logger.warn(e.getMessage());
        } catch (Exception e) {
            logger.error("Unknown exception: {}", e.getMessage());
        }
    }
}
