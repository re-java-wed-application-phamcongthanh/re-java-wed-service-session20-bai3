package com.example.inventory.models.services.impl;

import com.example.inventory.models.constants.OrderStatus;
import com.example.inventory.models.dtos.res.OrderSummaryDTO;
import com.example.inventory.models.entities.AppUser;
import com.example.inventory.models.entities.PurchaseOrder;
import com.example.inventory.models.repositories.IPurchaseOrderRepository;
import com.example.inventory.models.services.IOrderService;
import com.example.inventory.security.principal.MyUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements IOrderService {

    private final IPurchaseOrderRepository purchaseOrderRepository;

    @Override
    public OrderSummaryDTO getMyOrderSummary() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof MyUserDetails userDetails)) {
            throw new IllegalStateException("Authentication context is missing or invalid");
        }

        AppUser currentUser = userDetails.getUser();

        // 1. Fetch raw list of purchase orders for this user from database
        List<PurchaseOrder> rawOrders = purchaseOrderRepository.findAllByUserId(currentUser.getId());

        // 2. Perform Stream calculations (no traditional for/while loops and no arrays)
        
        // Calculate total spent: sum of quantity * unitPrice for all items of COMPLETED orders
        double totalSpent = rawOrders.stream()
                .filter(order -> order.getStatus() == OrderStatus.COMPLETED)
                .flatMap(order -> order.getOrderItems().stream())
                .mapToDouble(item -> item.getQuantity() * item.getUnitPrice())
                .sum();

        // Extract distinct product names purchased in COMPLETED orders
        List<String> purchasedItems = rawOrders.stream()
                .filter(order -> order.getStatus() == OrderStatus.COMPLETED)
                .flatMap(order -> order.getOrderItems().stream())
                .map(item -> item.getProduct().getName())
                .distinct()
                .collect(Collectors.toList());

        return OrderSummaryDTO.builder()
                .totalSpent(totalSpent)
                .purchasedItems(purchasedItems)
                .build();
    }
}
