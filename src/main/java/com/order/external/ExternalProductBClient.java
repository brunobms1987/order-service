package com.order.external;

import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
public interface ExternalProductBClient {
    Mono<String> receiveCalculatedOrder(String calculatedPayload);
}