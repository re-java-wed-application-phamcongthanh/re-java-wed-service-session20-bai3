package com.example.inventory.controllers;

import com.example.inventory.models.dtos.wrapper.DataRes;
import com.example.inventory.models.services.IOrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/inventory/orders")
@RequiredArgsConstructor
public class OrderController {

    private final IOrderService orderService;

    @GetMapping("/my-summary")
    public ResponseEntity<DataRes> getMyOrderSummary() {
        return ResponseEntity.ok(
                DataRes.builder()
                        .status(HttpStatus.OK)
                        .code(200)
                        .data(orderService.getMyOrderSummary())
                        .build()
        );
    }
}
