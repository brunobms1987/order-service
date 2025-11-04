package com.order.external;

import com.order.dto.OrderRequest;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
@Primary
public class ExternalProductAClientImpl implements ExternalProductAClient {

    @Override
    public Mono<String> calculateOrder(OrderRequest request) {
        // Simula cálculo: retorna "item1:10,item2:20" com total
        String[] items = request.getPayload().split(",");
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < items.length; i++) {
            result.append(items[i].trim()).append(":").append((i + 1) * 10);
            if (i < items.length - 1) result.append(",");
        }
        return Mono.just(result.toString());
    }
}