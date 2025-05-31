package com.example.service.service;

import com.example.service.common.exception.custom.ServiceNotAvailableException;
import org.apache.kafka.common.errors.InvalidRequestException;

import java.util.concurrent.Callable;

public interface PollingService {
    <T> T poll(Callable<T> callable) throws ServiceNotAvailableException, InvalidRequestException;
}
