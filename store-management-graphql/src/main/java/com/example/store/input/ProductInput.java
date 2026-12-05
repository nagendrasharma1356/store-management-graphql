package com.example.store.input;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ProductInput {
    private String name;
    private String sku;
    private String description;
    private Double price;
    private Integer stockQuantity;
    private String categoryId;
}
