package com.ecommerce.controller;

import com.ecommerce.dto.CartItem;
import com.ecommerce.model.Product;
import com.ecommerce.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpSession;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/cart")
@SessionAttributes("cart")
public class ClientCartController {
    @Autowired
    private ProductService productService;

    /**
     * Lấy hoặc tạo giỏ hàng từ Session
     */
    private List<CartItem> getCart(HttpSession session) {
        List<CartItem> cart = (List<CartItem>) session.getAttribute("cart");
        if (cart == null) {
            cart = new ArrayList<>();
            session.setAttribute("cart", cart);
        }
        return cart;
    }

    /**
     * Hiển thị giỏ hàng
     */
    @GetMapping
    public String viewCart(HttpSession session, Model model) {
        List<CartItem> cart = getCart(session);
        model.addAttribute("cart", cart);
        model.addAttribute("totalItems", cart.size());

        // Tính tổng tiền
        var totalPrice = cart.stream()
                .map(CartItem::getSubtotal)
                .reduce((a, b) -> a.add(b))
                .orElse(java.math.BigDecimal.ZERO);

        model.addAttribute("totalPrice", totalPrice);
        return "client/cart/view";
    }

    /**
     * Thêm sản phẩm vào giỏ hàng
     * POST /cart/add?productId=1&quantity=2
     */
    @PostMapping("/add")
    public String addToCart(
            @RequestParam Long productId,
            @RequestParam(defaultValue = "1") Integer quantity,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        try {
            Optional<Product> product = productService.getProductById(productId);
            if (!product.isPresent()) {
                redirectAttributes.addFlashAttribute("errorMessage", "Sản phẩm không tồn tại!");
                return "redirect:/shop";
            }

            // Kiểm tra tồn kho
            if (product.get().getStock() < quantity) {
                redirectAttributes.addFlashAttribute("errorMessage",
                        "Sản phẩm '" + product.get().getName() + "' không đủ số lượng! Tồn kho: " + product.get().getStock());
                return "redirect:/shop/" + productId;
            }

            List<CartItem> cart = getCart(session);
            Product prod = product.get();

            // Kiểm tra sản phẩm đã có trong giỏ hàng chưa
            Optional<CartItem> existingItem = cart.stream()
                    .filter(item -> item.getProductId().equals(productId))
                    .findFirst();

            if (existingItem.isPresent()) {
                // Nếu sản phẩm đã có, tăng số lượng
                CartItem item = existingItem.get();
                int newQuantity = item.getQuantity() + quantity;

                if (prod.getStock() < newQuantity) {
                    redirectAttributes.addFlashAttribute("errorMessage",
                            "Số lượng yêu cầu vượt quá tồn kho!");
                    return "redirect:/cart";
                }

                item.setQuantity(newQuantity);
            } else {
                // Nếu chưa có, thêm item mới vào giỏ
                CartItem newItem = new CartItem(
                        prod.getId(),
                        prod.getName(),
                        prod.getPrice(),
                        quantity,
                        prod.getImageUrl()
                );
                cart.add(newItem);
            }

            redirectAttributes.addFlashAttribute("successMessage",
                    "Đã thêm '" + prod.getName() + "' vào giỏ hàng!");
            return "redirect:/cart";

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Lỗi: " + e.getMessage());
            return "redirect:/shop";
        }
    }

    /**
     * Cập nhật số lượng sản phẩm trong giỏ
     * POST /cart/update?productId=1&quantity=5
     */
    @PostMapping("/update")
    public String updateCart(
            @RequestParam Long productId,
            @RequestParam Integer quantity,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        try {
            List<CartItem> cart = getCart(session);

            if (quantity <= 0) {
                cart.removeIf(item -> item.getProductId().equals(productId));
                redirectAttributes.addFlashAttribute("successMessage", "Sản phẩm đã bị xóa khỏi giỏ hàng!");
                return "redirect:/cart";
            }

            // Kiểm tra tồn kho
            Optional<Product> product = productService.getProductById(productId);
            if (product.isPresent() && product.get().getStock() < quantity) {
                redirectAttributes.addFlashAttribute("errorMessage",
                        "Số lượng vượt quá tồn kho! Tồn kho hiện tại: " + product.get().getStock());
                return "redirect:/cart";
            }

            // Cập nhật số lượng
            cart.stream()
                    .filter(item -> item.getProductId().equals(productId))
                    .forEach(item -> item.setQuantity(quantity));

            redirectAttributes.addFlashAttribute("successMessage", "Cập nhật giỏ hàng thành công!");
            return "redirect:/cart";

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Lỗi: " + e.getMessage());
            return "redirect:/cart";
        }
    }

    /**
     * Xóa sản phẩm khỏi giỏ hàng
     * GET /cart/remove?productId=1
     */
    @GetMapping("/remove")
    public String removeFromCart(
            @RequestParam Long productId,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        List<CartItem> cart = getCart(session);
        Optional<CartItem> item = cart.stream()
                .filter(cartItem -> cartItem.getProductId().equals(productId))
                .findFirst();

        if (item.isPresent()) {
            cart.remove(item.get());
            redirectAttributes.addFlashAttribute("successMessage", "Sản phẩm đã bị xóa khỏi giỏ hàng!");
        }

        return "redirect:/cart";
    }

    /**
     * Xóa toàn bộ giỏ hàng
     */
    @GetMapping("/clear")
    public String clearCart(HttpSession session, RedirectAttributes redirectAttributes) {
        List<CartItem> cart = getCart(session);
        cart.clear();
        redirectAttributes.addFlashAttribute("successMessage", "Giỏ hàng đã được xóa trống!");
        return "redirect:/shop";
    }
}