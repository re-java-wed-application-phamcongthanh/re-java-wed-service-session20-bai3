package com.example.inventory.models.services;

import com.example.inventory.models.dtos.res.OrderSummaryDTO;

public interface IOrderService {
    OrderSummaryDTO getMyOrderSummary();
}
