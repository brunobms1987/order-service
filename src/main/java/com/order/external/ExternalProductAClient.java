package com.order.external;

import com.order.dto.OrderRequest;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
public interface ExternalProductAClient {
    Mono<String> calculateOrder(OrderRequest request);
}