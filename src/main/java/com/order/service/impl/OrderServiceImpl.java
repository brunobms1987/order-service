package com.order.service.impl;

import com.order.dto.OrderRequest;
import com.order.dto.OrderResponse;
import com.order.model.Order;
import com.order.model.OrderStatus;
import com.order.repository.OrderRepository;
import com.order.service.OrderService;
import com.order.external.ExternalProductAClient;
import com.order.external.ExternalProductBClient;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final ExternalProductAClient productAClient;
    private final ExternalProductBClient productBClient;

    @Override
    @Transactional
    public OrderResponse processOrder(OrderRequest request) {
        if (orderRepository.existsByExternalId(request.getExternalId())) {
            throw new IllegalArgumentException("Pedido já processado: " + request.getExternalId());
        }

        Order order = Order.builder()
                .externalId(request.getExternalId())
                .requestPayload(request.getPayload())
                .status(OrderStatus.RECEIVED)
                .build();

        order = orderRepository.save(order);

        final Long orderId = order.getId();

        productAClient.calculateOrder(request)
                .subscribe(
                        calculated -> handleCalculationSuccess(orderId, calculated),
                        error -> handleCalculationError(orderId, error)
                );

        return OrderResponse.builder()
                .id(order.getId())
                .externalId(order.getExternalId())
                .status(order.getStatus())
                .build();
    }

    @Transactional
    public void handleCalculationSuccess(Long orderId, String calculatedPayload) {
        Order order = orderRepository.findById(orderId).orElseThrow();
        order.setCalculatedPayload(calculatedPayload);
        order.setTotalProducts(extractTotalProducts(calculatedPayload));
        order.setStatus(OrderStatus.CALCULATED);
        orderRepository.save(order);
        sendToExternalB(orderId);
    }

    @Transactional
    public void handleCalculationError(Long orderId, Throwable error) {
        Order order = orderRepository.findById(orderId).orElseThrow();
        order.setStatus(OrderStatus.ERROR);
        orderRepository.save(order);
    }

    @Override
    public void sendToExternalB(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .filter(o -> o.getStatus() == OrderStatus.CALCULATED)
                .orElseThrow(() -> new IllegalStateException("Pedido não calculado"));

        productBClient.receiveCalculatedOrder(order.getCalculatedPayload())
                .subscribe(
                        response -> updateStatus(orderId, OrderStatus.SENT_TO_B),
                        error -> updateStatus(orderId, OrderStatus.ERROR)
                );
    }

    private void updateStatus(Long orderId, OrderStatus status) {
        orderRepository.findById(orderId).ifPresent(o -> {
            o.setStatus(status);
            orderRepository.save(o);
        });
    }

    private Integer extractTotalProducts(String payload) {
        return payload != null && !payload.isEmpty() ? payload.split(",").length : 0;
    }
}