package com.order.dto;

import com.order.model.OrderStatus;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class OrderResponse {
    private Long id;
    private String externalId;
    private OrderStatus status;
    private Integer totalProducts;
}