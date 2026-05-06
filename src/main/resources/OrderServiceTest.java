package org.example.ecommerce.order;


import org.example.ecommerce.cart.*;
import org.example.ecommerce.common.exception.BusinessException;
import org.example.ecommerce.order.dto.CheckoutRequest;
import org.example.ecommerce.order.dto.OrderResponse;
import org.example.ecommerce.product.Product;
import org.example.ecommerce.user.User;
import org.example.ecommerce.user.UserRepository;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock OrderRepository orderRepository;
    @Mock CartRepository cartRepository;
    @Mock UserRepository userRepository;
    @InjectMocks OrderService orderService;

    private User user() {
        return User.builder().id(1L).email("alice@example.com")
                .firstName("Alice").lastName("Smith").build();
    }

    private Cart cartWithItems(User user) {
        Product product = Product.builder()
                .id(1L).name("Laptop").price(new BigDecimal("999.99")).stockQuantity(5).build();
        CartItem item = CartItem.builder().id(1L).product(product).quantity(2).build();
        Cart cart = Cart.builder().id(1L).user(user).build();
        item.setCart(cart);
        cart.getItems().add(item);
        return cart;
    }

    @Test
    void checkout_emptyCart_throws() {
        User user = user();
        Cart emptyCart = Cart.builder().id(1L).user(user).build();

        when(userRepository.findByEmail("alice@example.com")).thenReturn(Optional.of(user));
        when(cartRepository.findByUser(user)).thenReturn(Optional.of(emptyCart));

        CheckoutRequest req = new CheckoutRequest();
        req.setShippingAddress("123 Main St");
        req.setPaymentMethodId("pm_test");

        assertThatThrownBy(() -> orderService.checkout("alice@example.com", req))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("empty cart");
    }

    @Test
    void checkout_success_clearsCart() {
        User user = user();
        Cart cart = cartWithItems(user);

        when(userRepository.findByEmail("alice@example.com")).thenReturn(Optional.of(user));
        when(cartRepository.findByUser(user)).thenReturn(Optional.of(cart));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> {
            Order o = inv.getArgument(0);
            o = Order.builder().id(1L).user(user)
                    .totalAmount(new BigDecimal("1999.98"))
                    .status(OrderStatus.PENDING)
                    .shippingAddress("123 Main St")
                    .items(o.getItems()).build();
            return o;
        });

        CheckoutRequest req = new CheckoutRequest();
        req.setShippingAddress("123 Main St");
        req.setPaymentMethodId("pm_test");

        OrderResponse result = orderService.checkout("alice@example.com", req);

        assertThat(result.getStatus()).isEqualTo("PENDING");
        assertThat(cart.getItems()).isEmpty();
        verify(cartRepository).save(cart);
    }
}