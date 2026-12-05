package com.example.store.datafetcher;

import com.example.store.entity.Category;
import com.example.store.entity.Product;
import com.example.store.input.ProductInput;
import com.example.store.repository.CategoryRepository;
import com.example.store.repository.ProductRepository;
import com.netflix.graphql.dgs.DgsComponent;
import com.netflix.graphql.dgs.DgsMutation;
import com.netflix.graphql.dgs.DgsQuery;
import com.netflix.graphql.dgs.InputArgument;
import com.netflix.graphql.dgs.exceptions.DgsBadRequestException;
import com.netflix.graphql.dgs.exceptions.DgsEntityNotFoundException;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@DgsComponent
public class ProductDataFetcher {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public ProductDataFetcher(ProductRepository productRepository, CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    @DgsQuery
    public List<Product> products(@InputArgument String categoryId, @InputArgument String search) {
        boolean hasCategory = categoryId != null && !categoryId.isBlank();
        boolean hasSearch = search != null && !search.isBlank();

        if (hasCategory && hasSearch) {
            return productRepository.findByCategoryIdAndNameContainingIgnoreCase(Long.parseLong(categoryId), search);
        }
        if (hasCategory) {
            return productRepository.findByCategoryId(Long.parseLong(categoryId));
        }
        if (hasSearch) {
            return productRepository.findByNameContainingIgnoreCase(search);
        }
        return productRepository.findAll();
    }

    @DgsQuery
    public Product product(@InputArgument String id) {
        return productRepository.findById(Long.parseLong(id)).orElse(null);
    }

    @DgsQuery
    public List<Product> lowStockProducts(@InputArgument Integer threshold) {
        return productRepository.findByStockQuantityLessThanEqual(threshold == null ? 5 : threshold);
    }

    @DgsMutation
    public Product createProduct(@InputArgument ProductInput input) {
        if (productRepository.existsBySku(input.getSku())) {
            throw new DgsBadRequestException("SKU already exists: " + input.getSku());
        }
        Product product = new Product();
        apply(product, input);
        return productRepository.save(product);
    }

    @DgsMutation
    public Product updateProduct(@InputArgument String id, @InputArgument ProductInput input) {
        Product product = productRepository.findById(Long.parseLong(id))
                .orElseThrow(() -> new DgsEntityNotFoundException("Product not found: " + id));
        apply(product, input);
        return productRepository.save(product);
    }

    /** Add (positive delta) or remove (negative delta) stock. */
    @DgsMutation
    @Transactional
    public Product adjustStock(@InputArgument String productId, @InputArgument Integer delta) {
        Product product = productRepository.findById(Long.parseLong(productId))
                .orElseThrow(() -> new DgsEntityNotFoundException("Product not found: " + productId));
        int updated = product.getStockQuantity() + delta;
        if (updated < 0) {
            throw new DgsBadRequestException("Stock cannot go below zero (current: " + product.getStockQuantity() + ")");
        }
        product.setStockQuantity(updated);
        return productRepository.save(product);
    }

    @DgsMutation
    public boolean deleteProduct(@InputArgument String id) {
        long productId = Long.parseLong(id);
        if (!productRepository.existsById(productId)) {
            throw new DgsEntityNotFoundException("Product not found: " + id);
        }
        productRepository.deleteById(productId);
        return true;
    }

    private void apply(Product product, ProductInput input) {
        if (input.getPrice() == null || input.getPrice() < 0) {
            throw new DgsBadRequestException("Price must be zero or more");
        }
        if (input.getStockQuantity() == null || input.getStockQuantity() < 0) {
            throw new DgsBadRequestException("Stock quantity must be zero or more");
        }
        product.setName(input.getName());
        product.setSku(input.getSku());
        product.setDescription(input.getDescription());
        product.setPrice(BigDecimal.valueOf(input.getPrice()));
        product.setStockQuantity(input.getStockQuantity());

        if (input.getCategoryId() != null) {
            Category category = categoryRepository.findById(Long.parseLong(input.getCategoryId()))
                    .orElseThrow(() -> new DgsEntityNotFoundException("Category not found: " + input.getCategoryId()));
            product.setCategory(category);
        } else {
            product.setCategory(null);
        }
    }
}
