package com.example.store.datafetcher;

import com.example.store.entity.CustomerOrder;
import com.example.store.entity.OrderStatus;
import com.example.store.repository.CustomerRepository;
import com.example.store.repository.OrderRepository;
import com.example.store.repository.ProductRepository;
import com.netflix.graphql.dgs.DgsComponent;
import com.netflix.graphql.dgs.DgsQuery;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

@DgsComponent
public class StatsDataFetcher {

    private final ProductRepository productRepository;
    private final CustomerRepository customerRepository;
    private final OrderRepository orderRepository;

    public StatsDataFetcher(ProductRepository productRepository,
                            CustomerRepository customerRepository,
                            OrderRepository orderRepository) {
        this.productRepository = productRepository;
        this.customerRepository = customerRepository;
        this.orderRepository = orderRepository;
    }

    @DgsQuery
    public Map<String, Object> storeStats() {
        BigDecimal revenue = orderRepository.findAll().stream()
                .filter(o -> o.getStatus() != OrderStatus.CANCELLED)
                .map(CustomerOrder::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("totalProducts", (int) productRepository.count());
        stats.put("totalCustomers", (int) customerRepository.count());
        stats.put("totalOrders", (int) orderRepository.count());
        stats.put("lowStockProducts", productRepository.findByStockQuantityLessThanEqual(5).size());
        stats.put("totalRevenue", revenue);
        return stats;
    }
}
