package org.example.ecommerce.payment;

import org.example.ecommerce.common.response.ApiResponse;
import org.example.ecommerce.payment.dto.PaymentRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/charge")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<Map<String, String>> charge(@Valid @RequestBody PaymentRequest request) {
        String intentId = paymentService.createPaymentIntent(request);
        return ApiResponse.ok(Map.of("paymentIntentId", intentId));
    }

    @PostMapping("/refund/{orderId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> refund(@PathVariable Long orderId) {
        paymentService.refundOrder(orderId);
        return ApiResponse.ok("Refund processed", null);
    }
}