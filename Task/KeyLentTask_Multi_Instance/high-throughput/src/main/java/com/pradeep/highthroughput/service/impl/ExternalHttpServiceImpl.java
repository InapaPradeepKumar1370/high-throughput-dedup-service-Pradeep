package com.pradeep.highthroughput.service.impl;

import com.pradeep.highthroughput.service.IExternalHttpService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Service
@AllArgsConstructor
@Slf4j
public class ExternalHttpServiceImpl implements IExternalHttpService {
    private final WebClient webClient;

    @Override
    public Mono<Void> callExternal(String endpoint) {
        return webClient
                .get()
                .uri(endpoint)
                .retrieve()
                .toBodilessEntity()
                .doOnSuccess(resp -> log.info("External call to {} -> {}",endpoint,resp.getStatusCode()))
                .doOnError(e -> log.error("External call to {} failed: {}",endpoint,e.getMessage()))
                .then();
    }
}
