package com.example.store.repository;

import com.example.store.entity.CustomerOrder;
import com.example.store.entity.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<CustomerOrder, Long> {
    List<CustomerOrder> findByStatus(OrderStatus status);

    boolean existsByCustomerId(Long customerId);
}
