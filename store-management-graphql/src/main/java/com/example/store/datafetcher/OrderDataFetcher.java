package com.example.store.datafetcher;

import com.example.store.entity.CustomerOrder;
import com.example.store.entity.OrderStatus;
import com.example.store.input.PlaceOrderInput;
import com.example.store.repository.OrderRepository;
import com.example.store.service.OrderService;
import com.netflix.graphql.dgs.DgsComponent;
import com.netflix.graphql.dgs.DgsMutation;
import com.netflix.graphql.dgs.DgsQuery;
import com.netflix.graphql.dgs.InputArgument;

import java.util.List;

@DgsComponent
public class OrderDataFetcher {

    private final OrderRepository orderRepository;
    private final OrderService orderService;

    public OrderDataFetcher(OrderRepository orderRepository, OrderService orderService) {
        this.orderRepository = orderRepository;
        this.orderService = orderService;
    }

    @DgsQuery
    public List<CustomerOrder> orders(@InputArgument OrderStatus status) {
        return status == null ? orderRepository.findAll() : orderRepository.findByStatus(status);
    }

    @DgsQuery
    public CustomerOrder order(@InputArgument String id) {
        return orderRepository.findById(Long.parseLong(id)).orElse(null);
    }

    @DgsMutation
    public CustomerOrder placeOrder(@InputArgument PlaceOrderInput input) {
        return orderService.placeOrder(input);
    }

    @DgsMutation
    public CustomerOrder updateOrderStatus(@InputArgument String id, @InputArgument OrderStatus status) {
        return orderService.updateStatus(Long.parseLong(id), status);
    }
}
