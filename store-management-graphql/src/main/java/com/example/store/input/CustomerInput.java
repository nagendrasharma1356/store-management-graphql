package com.example.store.input;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CustomerInput {
    private String name;
    private String email;
    private String phone;
    private String address;
}
