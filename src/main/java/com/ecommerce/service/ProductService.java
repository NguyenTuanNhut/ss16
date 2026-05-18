package com.ecommerce.service;

import com.ecommerce.dto.ProductSalesStats;
import com.ecommerce.model.Category;
import com.ecommerce.model.Product;
import com.ecommerce.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ProductService {
    @Autowired
    private ProductRepository productRepository;

    public Page<Product> getAllProducts(int page, int size) {
        return productRepository.findAll(PageRequest.of(page, size));
    }

    public Optional<Product> getProductById(Long id) {
        return productRepository.findById(id);
    }

    public Product saveProduct(Product product) {
        return productRepository.save(product);
    }

    public Product updateProduct(Long id, Product productDetails) {
        Optional<Product> product = productRepository.findById(id);
        if (product.isPresent()) {
            Product prod = product.get();
            prod.setName(productDetails.getName());
            prod.setDescription(productDetails.getDescription());
            prod.setPrice(productDetails.getPrice());
            prod.setStock(productDetails.getStock());
            prod.setImageUrl(productDetails.getImageUrl());
            prod.setCategory(productDetails.getCategory());
            return productRepository.save(prod);
        }
        return null;
    }

    public void deleteProduct(Long id) {
        productRepository.deleteById(id);
    }

    public Page<Product> searchProducts(String keyword, Long categoryId, BigDecimal minPrice, BigDecimal maxPrice, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);

        // Nếu tất cả bộ lọc có giá trị, dùng custom query
        if (keyword != null && !keyword.isEmpty() && categoryId != null && categoryId > 0
                && minPrice != null && maxPrice != null) {
            return productRepository.searchProducts(keyword, categoryId, minPrice, maxPrice, pageable);
        }

        // Nếu chỉ có từ khóa
        if (keyword != null && !keyword.isEmpty() && (categoryId == null || categoryId <= 0)) {
            return productRepository.findByNameContainingIgnoreCase(keyword, pageable);
        }

        // Nếu chỉ lọc theo danh mục
        if (categoryId != null && categoryId > 0) {
            return productRepository.findByCategoryId(categoryId, pageable);
        }

        // Nếu chỉ lọc theo giá
        if (minPrice != null && maxPrice != null) {
            return productRepository.findByPriceBetween(minPrice, maxPrice, pageable);
        }

        // Nếu không có filter, trả về tất cả
        return getAllProducts(page, size);
    }

    public Page<Product> getProductsByCategory(Long categoryId, int page, int size) {
        return productRepository.findByCategoryId(categoryId, PageRequest.of(page, size));
    }

    public List<ProductSalesStats> getTopSellingProducts() {
        return productRepository.getTopSellingProducts();
    }

    public void reduceStock(Long productId, Integer quantity) throws Exception {
        Optional<Product> product = productRepository.findById(productId);
        if (product.isPresent()) {
            Product prod = product.get();
            if (prod.getStock() < quantity) {
                throw new Exception("Sản phẩm " + prod.getName() + " không đủ số lượng!");
            }
            prod.setStock(prod.getStock() - quantity);
            productRepository.save(prod);
        } else {
            throw new Exception("Sản phẩm không tồn tại!");
        }
    }

    // Dynamic Specification Search (nâng cao)
    public Page<Product> searchWithSpecification(String name, Long categoryId, BigDecimal minPrice, BigDecimal maxPrice, int page, int size) {
        Specification<Product> spec = Specification.where((Specification<Product>) null);

        if (name != null && !name.isEmpty()) {
            spec = spec.and((root, query, cb) -> cb.like(cb.lower(root.get("name")), "%" + name.toLowerCase() + "%"));
        }

        if (categoryId != null && categoryId > 0) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("category").get("id"), categoryId));
        }

        if (minPrice != null) {
            spec = spec.and((root, query, cb) -> cb.greaterThanOrEqualTo(root.get("price"), minPrice));
        }

        if (maxPrice != null) {
            spec = spec.and((root, query, cb) -> cb.lessThanOrEqualTo(root.get("price"), maxPrice));
        }

        return productRepository.findAll(spec, PageRequest.of(page, size));
    }
}