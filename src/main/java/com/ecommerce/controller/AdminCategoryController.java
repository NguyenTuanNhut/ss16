package com.ecommerce.controller;

import com.ecommerce.model.Category;
import com.ecommerce.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
@RequestMapping("/admin/categories")
public class AdminCategoryController {
    @Autowired
    private CategoryService categoryService;

    /**
     * Hiển thị danh sách danh mục
     */
    @GetMapping
    public String listCategories(Model model, @RequestParam(defaultValue = "0") int page) {
        model.addAttribute("categories", categoryService.getAllCategories(page, 10));
        model.addAttribute("currentPage", page);
        return "admin/categories/list";
    }

    /**
     * Hiển thị form thêm danh mục mới
     */
    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("category", new Category());
        return "admin/categories/form";
    }

    /**
     * Xử lý submit form thêm danh mục
     */
    @PostMapping("/add")
    public String addCategory(@ModelAttribute Category category, RedirectAttributes redirectAttributes) {
        try {
            categoryService.saveCategory(category);
            redirectAttributes.addFlashAttribute("successMessage", "Thêm danh mục thành công!");
            return "redirect:/admin/categories";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Lỗi: " + e.getMessage());
            return "redirect:/admin/categories/add";
        }
    }

    /**
     * Hiển thị form sửa danh mục
     */
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        Optional<Category> category = categoryService.getCategoryById(id);
        if (category.isPresent()) {
            model.addAttribute("category", category.get());
            return "admin/categories/form";
        }
        return "redirect:/admin/categories";
    }

    /**
     * Xử lý submit form sửa danh mục
     */
    @PostMapping("/edit/{id}")
    public String editCategory(@PathVariable Long id, @ModelAttribute Category categoryDetails, RedirectAttributes redirectAttributes) {
        try {
            Category updatedCategory = categoryService.updateCategory(id, categoryDetails);
            if (updatedCategory != null) {
                redirectAttributes.addFlashAttribute("successMessage", "Cập nhật danh mục thành công!");
                return "redirect:/admin/categories";
            } else {
                redirectAttributes.addFlashAttribute("errorMessage", "Danh mục không tồn tại!");
                return "redirect:/admin/categories";
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Lỗi: " + e.getMessage());
            return "redirect:/admin/categories/edit/" + id;
        }
    }

    /**
     * Xóa danh mục
     * ⚠️ RÀNG BUỘC: Nếu danh mục có sản phẩm, không cho phép xóa
     */
    @GetMapping("/delete/{id}")
    public String deleteCategory(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            if (categoryService.categoryHasProducts(id)) {
                // Nếu danh mục có sản phẩm, trả về thông báo lỗi
                redirectAttributes.addFlashAttribute("errorMessage",
                        "❌ Không thể xóa danh mục này! Danh mục hiện có sản phẩm. Vui lòng xóa hết sản phẩm trước.");
                return "redirect:/admin/categories";
            }

            boolean deleted = categoryService.deleteCategory(id);
            if (deleted) {
                redirectAttributes.addFlashAttribute("successMessage", "Xóa danh mục thành công!");
            } else {
                redirectAttributes.addFlashAttribute("errorMessage", "Không thể xóa danh mục này!");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Lỗi: " + e.getMessage());
        }
        return "redirect:/admin/categories";
    }
}