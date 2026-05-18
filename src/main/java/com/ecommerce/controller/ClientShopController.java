package com.ecommerce.controller;

import com.ecommerce.model.Category;
import com.ecommerce.model.Product;
import com.ecommerce.service.CategoryService;
import com.ecommerce.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@Controller
@RequestMapping("/shop")
public class ClientShopController {
    @Autowired
    private ProductService productService;

    @Autowired
    private CategoryService categoryService;

    /**
     * Trang chủ - Hiển thị danh sách sản phẩm với phân trang
     */
    @GetMapping
    public String shop(@RequestParam(defaultValue = "0") int page, Model model) {
        Page<Product> products = productService.getAllProducts(page, 12);
        List<Category> categories = categoryService.getAllCategories();

        model.addAttribute("products", products);
        model.addAttribute("categories", categories);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", products.getTotalPages());

        return "client/shop/index";
    }

    /**
     * Tìm kiếm sản phẩm với các bộ lọc
     * GET /shop/search?keyword=&categoryId=&minPrice=&maxPrice=&page=0
     *
     * FEATURE:
     * - Tìm kiếm theo tên sản phẩm (keyword)
     * - Lọc theo danh mục (categoryId)
     * - Lọc theo khoảng giá (minPrice - maxPrice)
     * - Phân trang
     */
    @GetMapping("/search")
    public String searchProducts(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(defaultValue = "0") int page,
            Model model) {

        // Nếu minPrice hoặc maxPrice không có, dùng giá mặc định
        if (minPrice == null) {
            minPrice = BigDecimal.ZERO;
        }
        if (maxPrice == null) {
            maxPrice = new BigDecimal("999999");
        }

        // Tìm kiếm sản phẩm
        Page<Product> products = productService.searchProducts(keyword, categoryId, minPrice, maxPrice, page, 12);
        List<Category> categories = categoryService.getAllCategories();

        // Đưa dữ liệu vào Model để render view
        model.addAttribute("products", products);
        model.addAttribute("categories", categories);
        model.addAttribute("keyword", keyword);
        model.addAttribute("categoryId", categoryId);
        model.addAttribute("minPrice", minPrice);
        model.addAttribute("maxPrice", maxPrice);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", products.getTotalPages());

        return "client/shop/search-results";
    }

    /**
     * Hiển thị chi tiết sản phẩm
     */
    @GetMapping("/{id}")
    public String productDetail(@PathVariable Long id, Model model) {
        var product = productService.getProductById(id);
        if (product.isPresent()) {
            model.addAttribute("product", product.get());
            return "client/shop/product-detail";
        }
        return "redirect:/shop";
    }
}