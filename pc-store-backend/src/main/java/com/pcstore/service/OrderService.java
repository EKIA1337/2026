package com.pcstore.service;

import com.pcstore.entity.*;
import com.pcstore.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderInfoRepository orderInfoRepository;
    private final OrderItemRepository orderItemRepository;
    private final CartItemRepository cartItemRepository;
    private final AddressRepository addressRepository;
    private final UserRepository userRepository;

    @Transactional
    public OrderInfo createOrder(Long userId, Long addressId, String paymentMethod) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Address address = addressRepository.findByIdAndUserId(addressId, userId)
                .orElseThrow(() -> new RuntimeException("Address not found"));

        List<CartItem> selectedItems = cartItemRepository.findByUserIdAndIsSelectedTrue(userId);
        if (selectedItems.isEmpty()) {
            throw new RuntimeException("No selected items in cart");
        }

        BigDecimal subtotal = selectedItems.stream()
                .map(item -> item.getProduct().getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal shippingFee = new BigDecimal("10.00");
        BigDecimal total = subtotal.add(shippingFee);

        String addressJson = String.format(
            "{\"name\":\"%s\",\"phone\":\"%s\",\"province\":\"%s\",\"city\":\"%s\",\"district\":\"%s\",\"street\":\"%s\",\"detailAddress\":\"%s\"}",
            address.getName(), address.getPhone(), address.getProvince(),
            address.getCity(), address.getDistrict(),
            address.getStreet() != null ? address.getStreet() : "",
            address.getDetailAddress()
        );

        String orderNumber = "ORD" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 4).toUpperCase();

        OrderInfo order = OrderInfo.builder()
                .user(user)
                .orderNumber(orderNumber)
                .addressSnapshot(addressJson)
                .paymentMethod(paymentMethod)
                .subtotal(subtotal)
                .shippingFee(shippingFee)
                .total(total)
                .status("PENDING_PAYMENT")
                .build();

        order = orderInfoRepository.save(order);

        List<OrderItem> orderItems = new ArrayList<>();
        for (CartItem cartItem : selectedItems) {
            OrderItem oi = OrderItem.builder()
                    .order(order)
                    .productId(cartItem.getProduct().getId())
                    .productName(cartItem.getProduct().getName())
                    .productImage(cartItem.getProduct().getImage())
                    .price(cartItem.getProduct().getPrice())
                    .quantity(cartItem.getQuantity())
                    .build();
            orderItems.add(orderItemRepository.save(oi));
        }
        order.setItems(orderItems);

        // Clear selected cart items
        for (CartItem item : selectedItems) {
            cartItemRepository.deleteById(item.getId());
        }

        return order;
    }

    public List<OrderInfo> getOrders(Long userId) {
        return orderInfoRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public List<OrderInfo> getOrdersByStatus(Long userId, String status) {
        return orderInfoRepository.findByUserIdAndStatusOrderByCreatedAtDesc(userId, status);
    }

    public OrderInfo getOrderDetail(Long userId, Long orderId) {
        return orderInfoRepository.findByIdAndUserId(orderId, userId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
    }

    @Transactional
    public OrderInfo updateOrderStatus(Long userId, Long orderId, String status) {
        OrderInfo order = orderInfoRepository.findByIdAndUserId(orderId, userId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        order.setStatus(status);
        return orderInfoRepository.save(order);
    }
}
