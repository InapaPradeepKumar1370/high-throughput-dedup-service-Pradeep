package com.pradeep.highthroughput.service;

import reactor.core.publisher.Mono;

public interface IExternalHttpService {

    Mono<Void> callExternal(String endpoint);
}
