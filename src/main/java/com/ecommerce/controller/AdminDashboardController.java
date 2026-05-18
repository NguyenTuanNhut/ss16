package com.ecommerce.controller;

import com.ecommerce.dto.DashboardStats;
import com.ecommerce.dto.ProductSalesStats;
import com.ecommerce.service.OrderService;
import com.ecommerce.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminDashboardController {
    @Autowired
    private OrderService orderService;

    @Autowired
    private ProductService productService;

    /**
     * Hiển thị dashboard admin
     * - Tổng doanh thu
     * - Tổng đơn hàng
     * - Tổng sản phẩm
     * - Tổng khách hàng
     * - Top 5 sản phẩm bán chạy
     */
    @GetMapping
    public String dashboard(Model model) {
        // Lấy thống kê tổng quan
        DashboardStats stats = orderService.getDashboardStats();
        model.addAttribute("stats", stats);

        // Lấy top 5 sản phẩm bán chạy nhất
        List<ProductSalesStats> topSellingProducts = productService.getTopSellingProducts();
        model.addAttribute("topSellingProducts", topSellingProducts);

        return "admin/dashboard";
    }

    @GetMapping("/dashboard")
    public String dashboardRedirect(Model model) {
        return dashboard(model);
    }
}