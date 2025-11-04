package com.order.service;

import com.order.dto.OrderRequest;
import com.order.model.Order;
import com.order.model.OrderStatus;
import com.order.repository.OrderRepository;
import com.order.external.ExternalProductAClient;
import com.order.external.ExternalProductBClient;
import com.order.service.impl.OrderServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import reactor.core.publisher.Mono;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class OrderServiceTest {

    @Mock private OrderRepository orderRepository;
    @Mock private ExternalProductAClient productAClient;
    @Mock private ExternalProductBClient productBClient;

    private OrderService orderService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        orderService = new OrderServiceImpl(orderRepository, productAClient, productBClient);
    }

    @Test
    void shouldProcessOrderAndTriggerCalculation() {
        OrderRequest request = new OrderRequest();
        request.setExternalId("EXT123");
        request.setPayload("item1,item2");

        when(orderRepository.existsByExternalId("EXT123")).thenReturn(false);
        when(orderRepository.save(any(Order.class))).thenAnswer(i -> i.getArgument(0));
        when(productAClient.calculateOrder(request)).thenReturn(Mono.just("calculated:2"));

        orderService.processOrder(request);

        ArgumentCaptor<Order> captor = ArgumentCaptor.forClass(Order.class);
        verify(orderRepository).save(captor.capture());
        assertEquals(OrderStatus.RECEIVED, captor.getValue().getStatus());
    }

    @Test
    void shouldPreventDuplicateOrder() {
        OrderRequest request = new OrderRequest();
        request.setExternalId("DUP001");

        when(orderRepository.existsByExternalId("DUP001")).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> orderService.processOrder(request));
    }
}