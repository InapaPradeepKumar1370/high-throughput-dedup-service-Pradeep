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
    public Mono<Void> callExternal(String url) {
        return webClient.get()
                .uri(url)
                .retrieve()
                .bodyToMono(Void.class)
                .doOnError(e -> log.error("External call to {} failed: {}", url, e.getMessage()))
                .onErrorResume(e -> Mono.empty()); // consume error, do not propagate
    }
}
