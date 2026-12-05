package com.example.store.datafetcher;

import com.example.store.entity.Category;
import com.example.store.entity.Product;
import com.example.store.input.CategoryInput;
import com.example.store.repository.CategoryRepository;
import com.example.store.repository.ProductRepository;
import com.netflix.graphql.dgs.*;
import com.netflix.graphql.dgs.exceptions.DgsBadRequestException;
import com.netflix.graphql.dgs.exceptions.DgsEntityNotFoundException;

import java.util.List;

@DgsComponent
public class CategoryDataFetcher {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public CategoryDataFetcher(CategoryRepository categoryRepository, ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    @DgsQuery
    public List<Category> categories() {
        return categoryRepository.findAll();
    }

    @DgsQuery
    public Category category(@InputArgument String id) {
        return categoryRepository.findById(Long.parseLong(id)).orElse(null);
    }

    @DgsData(parentType = "Category", field = "products")
    public List<Product> products(DgsDataFetchingEnvironment dfe) {
        Category category = dfe.getSource();
        return productRepository.findByCategoryId(category.getId());
    }

    @DgsMutation
    public Category createCategory(@InputArgument CategoryInput input) {
        if (categoryRepository.existsByName(input.getName())) {
            throw new DgsBadRequestException("Category already exists: " + input.getName());
        }
        return categoryRepository.save(new Category(input.getName(), input.getDescription()));
    }

    @DgsMutation
    public Category updateCategory(@InputArgument String id, @InputArgument CategoryInput input) {
        Category category = categoryRepository.findById(Long.parseLong(id))
                .orElseThrow(() -> new DgsEntityNotFoundException("Category not found: " + id));
        category.setName(input.getName());
        category.setDescription(input.getDescription());
        return categoryRepository.save(category);
    }

    @DgsMutation
    public boolean deleteCategory(@InputArgument String id) {
        long categoryId = Long.parseLong(id);
        if (!categoryRepository.existsById(categoryId)) {
            throw new DgsEntityNotFoundException("Category not found: " + id);
        }
        if (productRepository.existsByCategoryId(categoryId)) {
            throw new DgsBadRequestException("Category still has products; move or delete them first");
        }
        categoryRepository.deleteById(categoryId);
        return true;
    }
}
