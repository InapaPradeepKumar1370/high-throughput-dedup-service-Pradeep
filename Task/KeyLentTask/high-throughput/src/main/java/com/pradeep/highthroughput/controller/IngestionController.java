package com.pradeep.highthroughput.controller;

import com.pradeep.highthroughput.service.IDeduplicationService;
import com.pradeep.highthroughput.service.IExternalHttpService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/space")
@AllArgsConstructor
@Validated
@Slf4j
public class IngestionController  {

    private final IDeduplicationService iDeduplicationService;
    private final IExternalHttpService iExternalHttpService;

    @GetMapping("/accept")
    public ResponseEntity<String> acceptRequest( @Valid
            @RequestParam("id") String id,
            @RequestParam(value = "endpoint",required = false) String endpoint
    ){
        try {
            boolean isNew = iDeduplicationService.record(id); // returns true if new, false if duplicate

            if (!isNew) {
                return ResponseEntity.status(HttpStatus.CONFLICT).body("duplicate");
            }

            // Trigger external call asynchronously if endpoint provided
            if (endpoint != null && !endpoint.isEmpty()) {
                iExternalHttpService.callExternal(endpoint)
                        .doOnError(e -> log.error("External call failed: {}", e.getMessage()))
                        .onErrorResume(e -> Mono.empty())  // consume the error so it doesn’t propagate
                        .subscribe();
            }

            return ResponseEntity.ok("ok");
        } catch (Exception e) {
            log.error("Processing failed", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("failed");
        }
    }
}
