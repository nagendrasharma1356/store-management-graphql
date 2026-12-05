package com.example.store.service;

import com.example.store.entity.*;
import com.example.store.input.OrderItemInput;
import com.example.store.input.PlaceOrderInput;
import com.example.store.repository.CustomerRepository;
import com.example.store.repository.OrderRepository;
import com.example.store.repository.ProductRepository;
import com.netflix.graphql.dgs.exceptions.DgsBadRequestException;
import com.netflix.graphql.dgs.exceptions.DgsEntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;

    public OrderService(OrderRepository orderRepository,
                        CustomerRepository customerRepository,
                        ProductRepository productRepository) {
        this.orderRepository = orderRepository;
        this.customerRepository = customerRepository;
        this.productRepository = productRepository;
    }

    @Transactional
    public CustomerOrder placeOrder(PlaceOrderInput input) {
        if (input.getItems() == null || input.getItems().isEmpty()) {
            throw new DgsBadRequestException("An order needs at least one item");
        }
        Customer customer = customerRepository.findById(Long.parseLong(input.getCustomerId()))
                .orElseThrow(() -> new DgsEntityNotFoundException("Customer not found: " + input.getCustomerId()));

        CustomerOrder order = new CustomerOrder();
        order.setCustomer(customer);
        order.setStatus(OrderStatus.PENDING);

        for (OrderItemInput line : input.getItems()) {
            if (line.getQuantity() == null || line.getQuantity() <= 0) {
                throw new DgsBadRequestException("Quantity must be greater than 0");
            }
            Product product = productRepository.findById(Long.parseLong(line.getProductId()))
                    .orElseThrow(() -> new DgsEntityNotFoundException("Product not found: " + line.getProductId()));

            if (product.getStockQuantity() < line.getQuantity()) {
                throw new DgsBadRequestException("Insufficient stock for '" + product.getName()
                        + "'. Available: " + product.getStockQuantity() + ", requested: " + line.getQuantity());
            }
            product.setStockQuantity(product.getStockQuantity() - line.getQuantity());

            OrderItem item = new OrderItem();
            item.setProduct(product);
            item.setQuantity(line.getQuantity());
            item.setUnitPrice(product.getPrice());
            order.addItem(item);
        }
        return orderRepository.save(order);
    }

    @Transactional
    public CustomerOrder updateStatus(Long id, OrderStatus newStatus) {
        CustomerOrder order = orderRepository.findById(id)
                .orElseThrow(() -> new DgsEntityNotFoundException("Order not found: " + id));

        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new DgsBadRequestException("A cancelled order cannot be changed");
        }

        if (newStatus == OrderStatus.CANCELLED) {
            for (OrderItem item : order.getItems()) {
                Product p = item.getProduct();
                p.setStockQuantity(p.getStockQuantity() + item.getQuantity());
            }
        }
        order.setStatus(newStatus);
        return orderRepository.save(order);
    }
}
