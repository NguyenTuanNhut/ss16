package com.ecommerce.controller;

import com.ecommerce.dto.CartItem;
import com.ecommerce.dto.CheckoutRequest;
import com.ecommerce.model.Order;
import com.ecommerce.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import java.util.List;

@Controller
@RequestMapping("/checkout")
public class ClientCheckoutController {
    @Autowired
    private OrderService orderService;

    /**
     * Hiển thị trang Checkout
     * Khách hàng nhập thông tin giao hàng
     */
    @GetMapping
    public String showCheckout(HttpSession session, Model model) {
        List<CartItem> cart = (List<CartItem>) session.getAttribute("cart");

        // Nếu giỏ hàng trống, redirect về shop
        if (cart == null || cart.isEmpty()) {
            return "redirect:/shop";
        }

        // Tính tổng tiền
        var totalPrice = cart.stream()
                .map(CartItem::getSubtotal)
                .reduce((a, b) -> a.add(b))
                .orElse(java.math.BigDecimal.ZERO);

        model.addAttribute("cart", cart);
        model.addAttribute("totalPrice", totalPrice);
        model.addAttribute("checkoutRequest", new CheckoutRequest());

        return "client/checkout/index";
    }

    /**
     * Xử lý submit form thanh toán
     *
     * QUAN TRỌNG:
     * - OrderService.createOrder() được annotate với @Transactional
     * - Nếu bất kỳ step nào fail (tồn kho không đủ, lỗi DB...), toàn bộ sẽ ROLLBACK
     * - Exception được bắt ở đây và hiển thị thông báo lỗi cho user
     */
    @PostMapping("/process")
    public String processCheckout(
            @Valid @ModelAttribute CheckoutRequest checkoutRequest,
            BindingResult bindingResult,
            HttpSession session,
            RedirectAttributes redirectAttributes,
            Model model) {

        // Kiểm tra validation
        if (bindingResult.hasErrors()) {
            List<CartItem> cart = (List<CartItem>) session.getAttribute("cart");
            var totalPrice = cart.stream()
                    .map(CartItem::getSubtotal)
                    .reduce((a, b) -> a.add(b))
                    .orElse(java.math.BigDecimal.ZERO);

            model.addAttribute("cart", cart);
            model.addAttribute("totalPrice", totalPrice);
            return "client/checkout/index";
        }

        try {
            // Lấy giỏ hàng từ session
            List<CartItem> cart = (List<CartItem>) session.getAttribute("cart");

            if (cart == null || cart.isEmpty()) {
                redirectAttributes.addFlashAttribute("errorMessage", "Giỏ hàng trống!");
                return "redirect:/shop";
            }

            // Gọi OrderService.createOrder()
            // 🔑 Nếu exception xảy ra ở đây, @Transactional sẽ tự động ROLLBACK
            Order order = orderService.createOrder(checkoutRequest, cart);

            // Nếu tạo order thành công, xóa giỏ hàng khỏi session
            session.removeAttribute("cart");

            redirectAttributes.addFlashAttribute("successMessage",
                    "✅ Đặt hàng thành công! Mã đơn hàng: #" + order.getId());
            return "redirect:/shop";

        } catch (Exception e) {
            // Nếu có lỗi (tồn kho không đủ, user không tồn tại, v.v.), exception được bắt ở đây
            // Giỏ hàng vẫn giữ nguyên trong session, user có thể quay lại sửa
            redirectAttributes.addFlashAttribute("errorMessage",
                    "❌ Đặt hàng thất bại! " + e.getMessage());
            return "redirect:/cart";
        }
    }

    /**
     * Trang xác nhận thành công
     */
    @GetMapping("/success")
    public String success() {
        return "client/checkout/success";
    }
}