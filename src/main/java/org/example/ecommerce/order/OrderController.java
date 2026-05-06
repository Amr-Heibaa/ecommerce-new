package org.example.ecommerce.order;
import org.example.ecommerce.common.response.ApiResponse;
import org.example.ecommerce.order.dto.CheckoutRequest;
import org.example.ecommerce.order.dto.OrderResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping("/checkout")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<OrderResponse> checkout(@AuthenticationPrincipal UserDetails user,
                                               @Valid @RequestBody CheckoutRequest request) {
        return ApiResponse.ok("Order placed", orderService.checkout(user.getUsername(), request));
    }

    @GetMapping
    public ApiResponse<Page<OrderResponse>> myOrders(
            @AuthenticationPrincipal UserDetails user,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.ok(orderService.getUserOrders(user.getUsername(), page, size));
    }

    @GetMapping("/{id}")
    public ApiResponse<OrderResponse> getOrder(@AuthenticationPrincipal UserDetails user,
                                               @PathVariable Long id) {
        return ApiResponse.ok(orderService.getOrderById(id, user.getUsername()));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<OrderResponse> updateStatus(@PathVariable Long id,
                                                   @RequestParam OrderStatus status) {
        return ApiResponse.ok(orderService.updateStatus(id, status));
    }
}