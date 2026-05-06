package org.example.ecommerce.notification;


import org.example.ecommerce.order.Order;
import org.example.ecommerce.order.OrderItem;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import java.math.BigDecimal;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {

    private final JavaMailSender mailSender;

    @Value("${app.frontend-url}")
    private String frontendUrl;

    @Async
    public void sendOrderConfirmation(Order order) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(order.getUser().getEmail());
            helper.setSubject("Order Confirmed — #" + order.getId());
            helper.setText(buildOrderEmail(order), true);

            mailSender.send(message);
            log.info("Order confirmation sent for order {}", order.getId());
        } catch (MessagingException ex) {
            log.error("Failed to send order confirmation for order {}: {}", order.getId(), ex.getMessage());
        }
    }

    @Async
    public void sendShippingNotification(Order order, String trackingNumber) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(order.getUser().getEmail());
            helper.setSubject("Your Order #" + order.getId() + " Has Shipped!");
            helper.setText(buildShippingEmail(order, trackingNumber), true);

            mailSender.send(message);
        } catch (MessagingException ex) {
            log.error("Failed to send shipping notification for order {}: {}", order.getId(), ex.getMessage());
        }
    }

    private String buildOrderEmail(Order order) {
        StringBuilder items = new StringBuilder();
        for (OrderItem item : order.getItems()) {
            items.append(String.format(
                    "<tr><td style='padding:8px'>%s</td><td style='padding:8px;text-align:center'>%d</td>" +
                            "<td style='padding:8px;text-align:right'>$%.2f</td></tr>",
                    item.getProduct().getName(), item.getQuantity(), item.getSubtotal()
            ));
        }

        return """
            <html><body style='font-family:sans-serif;color:#333;max-width:600px;margin:0 auto'>
              <h2 style='color:#4f46e5'>Thanks for your order!</h2>
              <p>Hi %s, your order <strong>#%d</strong> has been confirmed.</p>
              <table width='100%%' style='border-collapse:collapse;margin:24px 0'>
                <thead>
                  <tr style='background:#f3f4f6'>
                    <th style='padding:8px;text-align:left'>Product</th>
                    <th style='padding:8px'>Qty</th>
                    <th style='padding:8px;text-align:right'>Subtotal</th>
                  </tr>
                </thead>
                <tbody>%s</tbody>
                <tfoot>
                  <tr style='font-weight:bold;border-top:2px solid #e5e7eb'>
                    <td colspan='2' style='padding:8px'>Total</td>
                    <td style='padding:8px;text-align:right'>$%.2f</td>
                  </tr>
                </tfoot>
              </table>
              <p><strong>Shipping to:</strong> %s</p>
              <a href='%s/orders/%d' style='display:inline-block;background:#4f46e5;color:#fff;padding:12px 24px;border-radius:6px;text-decoration:none;margin-top:16px'>
                View Order
              </a>
            </body></html>
            """.formatted(
                order.getUser().getFirstName(),
                order.getId(),
                items.toString(),
                order.getTotalAmount(),
                order.getShippingAddress(),
                frontendUrl,
                order.getId()
        );
    }

    private String buildShippingEmail(Order order, String trackingNumber) {
        return """
            <html><body style='font-family:sans-serif;color:#333;max-width:600px;margin:0 auto'>
              <h2 style='color:#059669'>Your order is on its way!</h2>
              <p>Hi %s, order <strong>#%d</strong> has been shipped.</p>
              <p><strong>Tracking number:</strong> %s</p>
              <a href='%s/orders/%d' style='display:inline-block;background:#059669;color:#fff;padding:12px 24px;border-radius:6px;text-decoration:none;margin-top:16px'>
                Track Order
              </a>
            </body></html>
            """.formatted(
                order.getUser().getFirstName(),
                order.getId(),
                trackingNumber,
                frontendUrl,
                order.getId()
        );
    }
}