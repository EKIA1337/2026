package com.pcstore.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class CartItemRequest {
    @NotNull
    private Long productId;

    @Min(1)
    private Integer quantity = 1;
}
