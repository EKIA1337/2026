package com.pcstore.controller;

import com.pcstore.dto.ApiResponse;
import com.pcstore.dto.OrderRequest;
import com.pcstore.entity.OrderInfo;
import com.pcstore.entity.User;
import com.pcstore.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<ApiResponse<OrderInfo>> createOrder(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody OrderRequest request) {
        OrderInfo order = orderService.createOrder(user.getId(), request.getAddressId(), request.getPaymentMethod());
        return ResponseEntity.ok(ApiResponse.success("Order created", order));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<OrderInfo>>> getOrders(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(ApiResponse.success(orderService.getOrders(user.getId())));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<ApiResponse<List<OrderInfo>>> getOrdersByStatus(
            @AuthenticationPrincipal User user,
            @PathVariable String status) {
        return ResponseEntity.ok(ApiResponse.success(orderService.getOrdersByStatus(user.getId(), status)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<OrderInfo>> getOrderDetail(
            @AuthenticationPrincipal User user,
            @PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(orderService.getOrderDetail(user.getId(), id)));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<ApiResponse<OrderInfo>> updateStatus(
            @AuthenticationPrincipal User user,
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        OrderInfo order = orderService.updateOrderStatus(user.getId(), id, body.get("status"));
        return ResponseEntity.ok(ApiResponse.success("Order status updated", order));
    }
}
