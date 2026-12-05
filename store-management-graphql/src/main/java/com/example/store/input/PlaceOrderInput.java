package com.example.store.input;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class PlaceOrderInput {
    private String customerId;
    private List<OrderItemInput> items;
}
