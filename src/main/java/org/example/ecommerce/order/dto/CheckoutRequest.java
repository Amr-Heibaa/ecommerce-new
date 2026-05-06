package org.example.ecommerce.order.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class CheckoutRequest {

    @NotBlank(message = "Shipping address is required")
    @Size(max = 300)
    private String shippingAddress;

    @NotBlank(message = "Payment method ID is required")
    private String paymentMethodId;
}