package org.example.ecommerce.payment;

import org.example.ecommerce.common.exception.BusinessException;
import org.example.ecommerce.common.exception.ResourceNotFoundException;
import org.example.ecommerce.notification.NotificationService;
import org.example.ecommerce.order.*;
import org.example.ecommerce.payment.dto.PaymentRequest;
import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import com.stripe.param.PaymentIntentCreateParams;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {

    private final OrderRepository orderRepository;
    private final NotificationService notificationService;

    @Value("${stripe.secret-key}")
    private String stripeSecretKey;

    @PostConstruct
    public void init() {
        Stripe.apiKey = stripeSecretKey;
    }

    @Transactional
    public String createPaymentIntent(PaymentRequest request) {
        Order order = orderRepository.findById(request.getOrderId())
                .orElseThrow(() -> new ResourceNotFoundException("Order", request.getOrderId()));

        if (order.getStatus() != OrderStatus.PENDING) {
            throw new BusinessException("Order is not in a payable state");
        }

        try {
            PaymentIntentCreateParams params = PaymentIntentCreateParams.builder()
                    .setAmount(request.getAmount().movePointRight(2).longValue())
                    .setCurrency(request.getCurrency().toLowerCase())
                    .setPaymentMethod(request.getPaymentMethodId())
                    .setConfirm(true)
                    .setReturnUrl("https://yourdomain.com/order/" + order.getId())
                    .build();

            PaymentIntent intent = PaymentIntent.create(params);

            order.setStatus(OrderStatus.PAID);
            order.setPaymentIntentId(intent.getId());
            orderRepository.save(order);

            notificationService.sendOrderConfirmation(order);

            return intent.getId();

        } catch (StripeException ex) {
            log.error("Stripe payment failed for order {}: {}", order.getId(), ex.getMessage());
            order.setStatus(OrderStatus.PENDING);
            orderRepository.save(order);
            throw new BusinessException("Payment failed: " + ex.getMessage(), HttpStatus.PAYMENT_REQUIRED);
        }
    }

    @Transactional
    public void refundOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", orderId));

        if (order.getStatus() != OrderStatus.PAID && order.getStatus() != OrderStatus.SHIPPED) {
            throw new BusinessException("Order cannot be refunded in its current state");
        }

        try {
            com.stripe.model.Refund.create(
                    com.stripe.param.RefundCreateParams.builder()
                            .setPaymentIntent(order.getPaymentIntentId())
                            .build()
            );
            order.setStatus(OrderStatus.REFUNDED);
            orderRepository.save(order);
        } catch (StripeException ex) {
            log.error("Refund failed for order {}: {}", orderId, ex.getMessage());
            throw new BusinessException("Refund failed: " + ex.getMessage());
        }
    }
}