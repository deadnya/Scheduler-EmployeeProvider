package com.example.service.feign;

import checkpoint3.common.random.ApiApi;
import org.springframework.cloud.openfeign.FeignClient;

@FeignClient(url = "${services.random-user.url}", name = "${services.random-user.name}")
public interface RandomUserServiceClient extends ApiApi {
}
