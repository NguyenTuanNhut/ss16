package com.ecommerce.service;

import com.ecommerce.model.Category;
import com.ecommerce.repository.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class CategoryService {
    @Autowired
    private CategoryRepository categoryRepository;

    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    public Page<Category> getAllCategories(int page, int size) {
        return categoryRepository.findAll(PageRequest.of(page, size));
    }

    public Optional<Category> getCategoryById(Long id) {
        return categoryRepository.findById(id);
    }

    public Category saveCategory(Category category) {
        return categoryRepository.save(category);
    }

    public Category updateCategory(Long id, Category categoryDetails) {
        Optional<Category> category = categoryRepository.findById(id);
        if (category.isPresent()) {
            Category cat = category.get();
            cat.setName(categoryDetails.getName());
            cat.setDescription(categoryDetails.getDescription());
            return categoryRepository.save(cat);
        }
        return null;
    }

    public boolean deleteCategory(Long id) {
        // Kiểm tra xem danh mục có sản phẩm hay không
        if (categoryRepository.hasProducts(id)) {
            return false; // Không thể xóa
        }
        categoryRepository.deleteById(id);
        return true;
    }

    public boolean categoryHasProducts(Long categoryId) {
        return categoryRepository.hasProducts(categoryId);
    }
}