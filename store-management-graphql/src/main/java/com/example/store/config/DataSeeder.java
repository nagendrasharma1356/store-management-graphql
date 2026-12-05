package com.example.store.config;

import com.example.store.entity.Category;
import com.example.store.entity.Customer;
import com.example.store.entity.Product;
import com.example.store.repository.CategoryRepository;
import com.example.store.repository.CustomerRepository;
import com.example.store.repository.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class DataSeeder implements CommandLineRunner {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final CustomerRepository customerRepository;

    public DataSeeder(CategoryRepository categoryRepository,
                      ProductRepository productRepository,
                      CustomerRepository customerRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
        this.customerRepository = customerRepository;
    }

    @Override
    public void run(String... args) {
        if (categoryRepository.count() > 0) {
            return;
        }
        Category grocery = categoryRepository.save(new Category("Grocery", "Daily food items"));
        Category stationery = categoryRepository.save(new Category("Stationery", "Office and school supplies"));
        Category electronics = categoryRepository.save(new Category("Electronics", "Small gadgets and accessories"));

        productRepository.save(product("Basmati Rice 5kg", "GRO-001", "Premium long grain rice", "525.00", 40, grocery));
        productRepository.save(product("Sunflower Oil 1L", "GRO-002", "Refined sunflower oil", "165.50", 3, grocery));
        productRepository.save(product("Notebook A4", "STA-001", "200 pages ruled notebook", "60.00", 120, stationery));
        productRepository.save(product("Ball Pen (Pack of 10)", "STA-002", "Blue ink ball pens", "50.00", 4, stationery));
        productRepository.save(product("USB-C Cable 1m", "ELE-001", "Fast charging cable", "299.00", 25, electronics));

        customerRepository.save(customer("Asha Verma", "asha@example.com", "9876543210", "12 MG Road, Pune"));
        customerRepository.save(customer("Ravi Kumar", "ravi@example.com", "9123456780", "45 Lake View, Chennai"));
    }

    private Product product(String name, String sku, String desc, String price, int stock, Category category) {
        Product p = new Product();
        p.setName(name);
        p.setSku(sku);
        p.setDescription(desc);
        p.setPrice(new BigDecimal(price));
        p.setStockQuantity(stock);
        p.setCategory(category);
        return p;
    }

    private Customer customer(String name, String email, String phone, String address) {
        Customer c = new Customer();
        c.setName(name);
        c.setEmail(email);
        c.setPhone(phone);
        c.setAddress(address);
        return c;
    }
}
