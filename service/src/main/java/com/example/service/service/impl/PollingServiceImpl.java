package com.example.service.service.impl;

import com.example.service.common.exception.custom.InvalidRequestException;
import com.example.service.common.exception.custom.ServiceNotAvailableException;
import com.example.service.service.PollingService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.concurrent.*;

/**
 * Implementation of the {@link PollingService} interface. This class provides a mechanism to
 * poll a callable operation, retrying in case of failure or service unavailability.  It handles
 * 4xx client errors by throwing an {@link InvalidRequestException} and retries 5xx server errors
 * up to a configurable maximum number of retries.
 */
@Service
@Slf4j
public class PollingServiceImpl implements PollingService {

    @Value("${services.checkpoint2.polling.retries}")
    private int maxRetries;

    @Value("${services.checkpoint2.polling.interval}")
    private Duration retryInterval;

    @Value("${services.checkpoint2.polling.timeout}")
    private Duration timeout;

    private final ExecutorService executorService = Executors.newFixedThreadPool(1);

    /**
     * Polls the provided callable operation, retrying in case of failure or service unavailability.
     * The operation is executed within a timeout, and the method retries up to a maximum number
     * of times as configured by {@code services.checkpoint2.polling.retries}.
     *
     * @param <T>      The return type of the callable operation.
     * @param callable The callable operation to poll.
     * @return The result of the callable operation.
     * @throws ServiceNotAvailableException If the service is unavailable after the maximum number of retries.
     * @throws InvalidRequestException If the service returns a 4xx client error.
     */
    @Override
    public <T> T poll(Callable<T> callable) throws ServiceNotAvailableException, InvalidRequestException {
        int retryCount = 0;
        while (retryCount < maxRetries) {
            try {
                Future<T> future = executorService.submit(callable);
                T result = future.get(timeout.getSeconds(), TimeUnit.SECONDS);

                if (result instanceof ResponseEntity<?> responseEntity) {
                    if (responseEntity.getStatusCode().is5xxServerError()) {
                        log.warn("Received 5xx status code: {}. Attempting retry", responseEntity.getStatusCode());
                        retryCount++;
                        if (retryCount >= maxRetries) {
                            throw new ServiceNotAvailableException(
                                    "Schedule service unavailable after " + maxRetries + " retries");
                        }
                        sleepBeforeRetry();
                        continue;
                    }

                    if (responseEntity.getStatusCode().is4xxClientError()) {
                        throw new InvalidRequestException((HttpStatus) responseEntity.getStatusCode(), "Invalid request");
                    }
                }

                return result;
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.warn("Interrupted while polling service. Attempting retry");
                retryCount++;
            } catch (ExecutionException e) {
                Throwable cause = e.getCause();
                if (cause instanceof feign.RetryableException) {
                    if (cause.getMessage().contains("Connection refused")) {
                        log.warn("Connection refused. Attempting retry (attempt {}/{})", retryCount + 1, maxRetries);
                    } else {
                        log.warn("Feign RetryableException during service call: {}", cause.getMessage(), cause);
                    }

                } else {
                    log.warn("Exception during service call: {}", e.getMessage(), e);
                }
                retryCount++;
            } catch (TimeoutException e) {
                log.warn("Timeout while calling service. Attempting retry");
                retryCount++;
            }

            if (retryCount < maxRetries) {
                sleepBeforeRetry();
            }
        }

        throw new ServiceNotAvailableException("Schedule service unavailable after " + maxRetries + " retries");
    }

    /**
     * Sleeps for the configured retry interval. This method is used to pause before attempting
     * another retry of the callable operation.
     */
    private void sleepBeforeRetry() {
        try {
            Thread.sleep(retryInterval.toMillis());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("Interrupted while waiting for retry");
        }
    }
}
