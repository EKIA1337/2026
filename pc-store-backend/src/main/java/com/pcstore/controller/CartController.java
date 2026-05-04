package com.pcstore.controller;

import com.pcstore.dto.ApiResponse;
import com.pcstore.dto.CartItemRequest;
import com.pcstore.entity.CartItem;
import com.pcstore.entity.User;
import com.pcstore.service.CartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<CartItem>>> getCart(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(ApiResponse.success(cartService.getCartItems(user.getId())));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<CartItem>> addToCart(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody CartItemRequest request) {
        CartItem item = cartService.addToCart(user.getId(), request.getProductId(), request.getQuantity());
        return ResponseEntity.ok(ApiResponse.success("Added to cart", item));
    }

    @PutMapping("/{id}/quantity")
    public ResponseEntity<ApiResponse<CartItem>> updateQuantity(
            @AuthenticationPrincipal User user,
            @PathVariable Long id,
            @RequestBody Map<String, Integer> body) {
        CartItem item = cartService.updateQuantity(user.getId(), id, body.get("quantity"));
        return ResponseEntity.ok(ApiResponse.success(item));
    }

    @PutMapping("/{id}/selected")
    public ResponseEntity<ApiResponse<CartItem>> updateSelected(
            @AuthenticationPrincipal User user,
            @PathVariable Long id,
            @RequestBody Map<String, Boolean> body) {
        CartItem item = cartService.updateSelected(user.getId(), id, body.get("selected"));
        return ResponseEntity.ok(ApiResponse.success(item));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> removeFromCart(
            @AuthenticationPrincipal User user,
            @PathVariable Long id) {
        cartService.removeFromCart(user.getId(), id);
        return ResponseEntity.ok(ApiResponse.success("Removed from cart", null));
    }

    @DeleteMapping
    public ResponseEntity<ApiResponse<Void>> clearCart(@AuthenticationPrincipal User user) {
        cartService.clearCart(user.getId());
        return ResponseEntity.ok(ApiResponse.success("Cart cleared", null));
    }
}
