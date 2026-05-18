package com.ecommerce.service;

import com.ecommerce.dto.CartItem;
import com.ecommerce.dto.CheckoutRequest;
import com.ecommerce.dto.DashboardStats;
import com.ecommerce.model.Order;
import com.ecommerce.model.OrderDetail;
import com.ecommerce.model.Product;
import com.ecommerce.model.User;
import com.ecommerce.repository.OrderRepository;
import com.ecommerce.repository.ProductRepository;
import com.ecommerce.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class OrderService {
    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private UserRepository userRepository;

    /**
     * Xử lý thanh toán và tạo đơn hàng
     * QUAN TRỌNG: Phương thức này được annotate với @Transactional
     * Nếu bất kỳ step nào fail, toàn bộ transaction sẽ ROLLBACK
     */
    public Order createOrder(CheckoutRequest checkoutRequest, List<CartItem> cartItems) throws Exception {
        // Step 1: Lưu hoặc tìm User
        Optional<User> existingUser = userRepository.findByEmail(checkoutRequest.getEmail());
        User user;

        if (existingUser.isPresent()) {
            user = existingUser.get();
        } else {
            user = new User();
            user.setFullName(checkoutRequest.getFullName());
            user.setEmail(checkoutRequest.getEmail());
            user.setPhone(checkoutRequest.getPhone());
            user.setAddress(checkoutRequest.getAddress());
            user.setCity(checkoutRequest.getCity());
            user.setDistrict(checkoutRequest.getDistrict());
            user = userRepository.save(user);
        }

        // Step 2: Tạo đơn hàng (Order)
        Order order = new Order();
        order.setUser(user);
        order.setShippingAddress(checkoutRequest.getAddress());
        order.setShippingCity(checkoutRequest.getCity());
        order.setShippingDistrict(checkoutRequest.getDistrict());
        order.setStatus("PENDING");

        BigDecimal totalAmount = BigDecimal.ZERO;

        // Step 3: Xử lý từng sản phẩm trong giỏ hàng
        // ⚠️ Nếu bất kỳ sản phẩm nào không đủ số lượng, Exception sẽ được ném
        // Toàn bộ transaction sẽ ROLLBACK (không lưu order, không lưu orderdetail)
        for (CartItem item : cartItems) {
            Optional<Product> productOpt = productRepository.findById(item.getProductId());

            if (!productOpt.isPresent()) {
                throw new Exception("Sản phẩm ID " + item.getProductId() + " không tồn tại!");
            }

            Product product = productOpt.get();

            // Kiểm tra tồn kho
            if (product.getStock() < item.getQuantity()) {
                throw new Exception("Sản phẩm '" + product.getName() + "' không đủ số lượng! " +
                        "Tồn kho hiện tại: " + product.getStock() + ", Bạn muốn: " + item.getQuantity());
            }

            // Tạo OrderDetail
            OrderDetail detail = new OrderDetail();
            detail.setOrder(order);
            detail.setProduct(product);
            detail.setQuantity(item.getQuantity());
            detail.setUnitPrice(item.getPrice());
            detail.setSubtotal(item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));

            order.getOrderDetails().add(detail);
            totalAmount = totalAmount.add(detail.getSubtotal());

            // Trừ tồn kho
            product.setStock(product.getStock() - item.getQuantity());
            productRepository.save(product);
        }

        order.setTotalAmount(totalAmount);
        order = orderRepository.save(order);

        return order;
    }

    public Page<Order> getAllOrders(int page, int size) {
        return orderRepository.findAll(PageRequest.of(page, size));
    }

    public Page<Order> getOrdersByUser(Long userId, int page, int size) {
        return orderRepository.findByUserId(userId, PageRequest.of(page, size));
    }

    public Page<Order> getOrdersByStatus(String status, int page, int size) {
        return orderRepository.findByStatus(status, PageRequest.of(page, size));
    }

    public Optional<Order> getOrderById(Long id) {
        return orderRepository.findById(id);
    }

    public Order updateOrderStatus(Long id, String status) {
        Optional<Order> order = orderRepository.findById(id);
        if (order.isPresent()) {
            Order ord = order.get();
            ord.setStatus(status);
            return orderRepository.save(ord);
        }
        return null;
    }

    // Dashboard Statistics
    public DashboardStats getDashboardStats() {
        BigDecimal totalRevenue = orderRepository.getTotalRevenue();
        Long totalOrders = orderRepository.countAllOrders();
        Long totalProducts = (long) productRepository.findAll().size();
        Long totalUsers = userRepository.countAllUsers();

        if (totalRevenue == null) {
            totalRevenue = BigDecimal.ZERO;
        }

        return new DashboardStats(totalRevenue, totalOrders, totalProducts, totalUsers);
    }
}