package org.example.ecommerce.order;
import org.example.ecommerce.cart.Cart;
import org.example.ecommerce.cart.CartRepository;
import org.example.ecommerce.common.exception.BusinessException;
import org.example.ecommerce.common.exception.ResourceNotFoundException;
import org.example.ecommerce.order.dto.CheckoutRequest;
import org.example.ecommerce.order.dto.OrderResponse;
import org.example.ecommerce.user.User;
import org.example.ecommerce.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final UserRepository userRepository;

    @Transactional
    public OrderResponse checkout(String email, CheckoutRequest request) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));

        Cart cart = cartRepository.findByUser(user)
                .orElseThrow(() -> new BusinessException("Cart is empty"));

        if (cart.getItems().isEmpty()) {
            throw new BusinessException("Cannot checkout with an empty cart");
        }

        // Validate stock and build order items
        List<OrderItem> orderItems = cart.getItems().stream().map(cartItem -> {
            cartItem.getProduct().decreaseStock(cartItem.getQuantity());
            return OrderItem.builder()
                    .product(cartItem.getProduct())
                    .quantity(cartItem.getQuantity())
                    .unitPrice(cartItem.getProduct().getPrice())
                    .build();
        }).toList();

        Order order = Order.builder()
                .user(user)
                .totalAmount(cart.getTotal())
                .shippingAddress(request.getShippingAddress())
                .build();

        orderItems.forEach(item -> { item.setOrder(order); order.getItems().add(item); });

        cart.clear();
        cartRepository.save(cart);

        return OrderResponse.from(orderRepository.save(order));
    }

    @Transactional(readOnly = true)
    public Page<OrderResponse> getUserOrders(String email, int page, int size) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));
        return orderRepository.findByUserOrderByCreatedAtDesc(user, PageRequest.of(page, size))
                .map(OrderResponse::from);
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Long id, String email) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order", id));
        if (!order.getUser().getEmail().equals(email)) {
            throw new BusinessException("Access denied to this order");
        }
        return OrderResponse.from(order);
    }

    @Transactional
    public OrderResponse updateStatus(Long id, OrderStatus status) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order", id));
        order.setStatus(status);
        return OrderResponse.from(orderRepository.save(order));
    }
}