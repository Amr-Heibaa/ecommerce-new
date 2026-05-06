package org.example.ecommerce.cart;
import org.example.ecommerce.cart.dto.CartItemRequest;
import org.example.ecommerce.cart.dto.CartResponse;
import org.example.ecommerce.common.response.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @GetMapping
    public ApiResponse<CartResponse> getCart(@AuthenticationPrincipal UserDetails user) {
        return ApiResponse.ok(cartService.getCart(user.getUsername()));
    }

    @PostMapping("/items")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<CartResponse> addItem(@AuthenticationPrincipal UserDetails user,
                                             @Valid @RequestBody CartItemRequest request) {
        return ApiResponse.ok(cartService.addItem(user.getUsername(), request));
    }

    @DeleteMapping("/items/{itemId}")
    public ApiResponse<CartResponse> removeItem(@AuthenticationPrincipal UserDetails user,
                                                @PathVariable Long itemId) {
        return ApiResponse.ok(cartService.removeItem(user.getUsername(), itemId));
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void clearCart(@AuthenticationPrincipal UserDetails user) {
        cartService.clearCart(user.getUsername());
    }
}