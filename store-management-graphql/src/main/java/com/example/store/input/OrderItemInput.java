package com.example.store.input;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class OrderItemInput {
    private String productId;
    private Integer quantity;
}
