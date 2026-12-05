package com.example.store.datafetcher;

import com.example.store.entity.Customer;
import com.example.store.input.CustomerInput;
import com.example.store.repository.CustomerRepository;
import com.example.store.repository.OrderRepository;
import com.netflix.graphql.dgs.DgsComponent;
import com.netflix.graphql.dgs.DgsMutation;
import com.netflix.graphql.dgs.DgsQuery;
import com.netflix.graphql.dgs.InputArgument;
import com.netflix.graphql.dgs.exceptions.DgsBadRequestException;
import com.netflix.graphql.dgs.exceptions.DgsEntityNotFoundException;

import java.util.List;

@DgsComponent
public class CustomerDataFetcher {

    private final CustomerRepository customerRepository;
    private final OrderRepository orderRepository;

    public CustomerDataFetcher(CustomerRepository customerRepository, OrderRepository orderRepository) {
        this.customerRepository = customerRepository;
        this.orderRepository = orderRepository;
    }

    @DgsQuery
    public List<Customer> customers() {
        return customerRepository.findAll();
    }

    @DgsQuery
    public Customer customer(@InputArgument String id) {
        return customerRepository.findById(Long.parseLong(id)).orElse(null);
    }

    @DgsMutation
    public Customer createCustomer(@InputArgument CustomerInput input) {
        if (customerRepository.existsByEmail(input.getEmail())) {
            throw new DgsBadRequestException("Email already registered: " + input.getEmail());
        }
        Customer customer = new Customer();
        apply(customer, input);
        return customerRepository.save(customer);
    }

    @DgsMutation
    public Customer updateCustomer(@InputArgument String id, @InputArgument CustomerInput input) {
        Customer customer = customerRepository.findById(Long.parseLong(id))
                .orElseThrow(() -> new DgsEntityNotFoundException("Customer not found: " + id));
        apply(customer, input);
        return customerRepository.save(customer);
    }

    @DgsMutation
    public boolean deleteCustomer(@InputArgument String id) {
        long customerId = Long.parseLong(id);
        if (!customerRepository.existsById(customerId)) {
            throw new DgsEntityNotFoundException("Customer not found: " + id);
        }
        if (orderRepository.existsByCustomerId(customerId)) {
            throw new DgsBadRequestException("Customer has orders and cannot be deleted");
        }
        customerRepository.deleteById(customerId);
        return true;
    }

    private void apply(Customer customer, CustomerInput input) {
        customer.setName(input.getName());
        customer.setEmail(input.getEmail());
        customer.setPhone(input.getPhone());
        customer.setAddress(input.getAddress());
    }
}
