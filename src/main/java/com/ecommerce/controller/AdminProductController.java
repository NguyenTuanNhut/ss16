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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/admin/products")
public class AdminProductController {
    @Autowired
    private ProductService productService;

    @Autowired
    private CategoryService categoryService;

    /**
     * Hiển thị danh sách sản phẩm
     */
    @GetMapping
    public String listProducts(Model model, @RequestParam(defaultValue = "0") int page) {
        Page<Product> products = productService.getAllProducts(page, 10);
        model.addAttribute("products", products);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", products.getTotalPages());
        return "admin/products/list";
    }

    /**
     * Hiển thị form thêm sản phẩm mới
     */
    @GetMapping("/add")
    public String showAddForm(Model model) {
        List<Category> categories = categoryService.getAllCategories();
        model.addAttribute("product", new Product());
        model.addAttribute("categories", categories);
        return "admin/products/form";
    }

    /**
     * Xử lý submit form thêm sản phẩm
     */
    @PostMapping("/add")
    public String addProduct(@ModelAttribute Product product, RedirectAttributes redirectAttributes) {
        try {
            productService.saveProduct(product);
            redirectAttributes.addFlashAttribute("successMessage", "Thêm sản phẩm thành công!");
            return "redirect:/admin/products";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Lỗi: " + e.getMessage());
            return "redirect:/admin/products/add";
        }
    }

    /**
     * Hiển thị form sửa sản phẩm
     */
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        Optional<Product> product = productService.getProductById(id);
        List<Category> categories = categoryService.getAllCategories();

        if (product.isPresent()) {
            model.addAttribute("product", product.get());
            model.addAttribute("categories", categories);
            return "admin/products/form";
        }

        return "redirect:/admin/products";
    }

    /**
     * Xử lý submit form sửa sản phẩm
     */
    @PostMapping("/edit/{id}")
    public String editProduct(@PathVariable Long id, @ModelAttribute Product productDetails, RedirectAttributes redirectAttributes) {
        try {
            Product updatedProduct = productService.updateProduct(id, productDetails);
            if (updatedProduct != null) {
                redirectAttributes.addFlashAttribute("successMessage", "Cập nhật sản phẩm thành công!");
                return "redirect:/admin/products";
            } else {
                redirectAttributes.addFlashAttribute("errorMessage", "Sản phẩm không tồn tại!");
                return "redirect:/admin/products";
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Lỗi: " + e.getMessage());
            return "redirect:/admin/products/edit/" + id;
        }
    }

    /**
     * Xóa sản phẩm
     */
    @GetMapping("/delete/{id}")
    public String deleteProduct(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            productService.deleteProduct(id);
            redirectAttributes.addFlashAttribute("successMessage", "Xóa sản phẩm thành công!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Lỗi: " + e.getMessage());
        }
        return "redirect:/admin/products";
    }

    /**
     * Khởi tạo dữ liệu mẫu (để test khi bị lỗi không hiện data)
     */
    @GetMapping("/init-data")
    @ResponseBody
    public String initData() {
        try {
            // Kiểm tra xem đã có category chưa
            if (categoryService.getAllCategories().isEmpty()) {
                Category cat1 = new Category();
                cat1.setName("Đồ ăn nhẹ");
                cat1.setDescription("Các loại bánh kẹo, snack");
                categoryService.saveCategory(cat1);

                Category cat2 = new Category();
                cat2.setName("Nước uống");
                cat2.setDescription("Nước ngọt, nước suối");
                categoryService.saveCategory(cat2);

                Product p1 = new Product();
                p1.setName("Bánh Snack Khoai Tây");
                p1.setPrice(new java.math.BigDecimal("15000"));
                p1.setStock(50);
                p1.setCategory(cat1);
                productService.saveProduct(p1);

                Product p2 = new Product();
                p2.setName("Nước Ngọt Coca Cola");
                p2.setPrice(new java.math.BigDecimal("10000"));
                p2.setStock(100);
                p2.setCategory(cat2);
                productService.saveProduct(p2);

                return "Đã tạo dữ liệu mẫu thành công! Bạn hãy quay lại trang /admin/products để xem.";
            } else {
                return "Dữ liệu đã tồn tại trong database, không cần tạo thêm. Nếu vẫn không thấy, vui lòng kiểm tra lại bảng products.";
            }
        } catch (Exception e) {
            return "Lỗi khi tạo dữ liệu mẫu: " + e.getMessage();
        }
    }
}