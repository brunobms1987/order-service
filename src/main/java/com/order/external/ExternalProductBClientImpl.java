package com.order.external;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
@Primary
public class ExternalProductBClientImpl implements ExternalProductBClient {

    @Override
    public Mono<String> receiveCalculatedOrder(String calculatedPayload) {
        // Simula envio com sucesso
        System.out.println("Enviado para Product B: " + calculatedPayload);
        return Mono.just("OK");
    }
}