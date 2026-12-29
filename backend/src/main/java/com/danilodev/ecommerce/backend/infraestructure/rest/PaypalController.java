package com.danilodev.ecommerce.backend.infraestructure.rest;

import com.danilodev.ecommerce.backend.application.OrderService;
import com.danilodev.ecommerce.backend.domain.exception.NotFoundException;
import com.danilodev.ecommerce.backend.domain.exception.OutOfStockException;
import com.danilodev.ecommerce.backend.domain.model.Order;
import com.danilodev.ecommerce.backend.domain.model.OrderState;
import com.danilodev.ecommerce.backend.domain.model.UrlPaypalResponse;
import com.danilodev.ecommerce.backend.infraestructure.dto.PaymentRequest;
import com.danilodev.ecommerce.backend.infraestructure.service.PaypalService;
import com.paypal.api.payments.Links;
import com.paypal.api.payments.Payment;
import com.paypal.base.rest.PayPalRESTException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.view.RedirectView;

@Slf4j
@RestController
@RequestMapping("/api/v1/payment")
public class PaypalController {
    private final PaypalService paypalService;
    private final OrderService orderService;
    private final CurrentUser currentUser;
    private final String backendUrl;
    private final String frontendUrl;
    private final String currency;

    public PaypalController(PaypalService paypalService, OrderService orderService, CurrentUser currentUser,
                            @Value("${app.backend-url}") String backendUrl,
                            @Value("${app.frontend-url}") String frontendUrl,
                            @Value("${app.currency}") String currency) {
        this.paypalService = paypalService;
        this.orderService = orderService;
        this.currentUser = currentUser;
        this.backendUrl = backendUrl;
        this.frontendUrl = frontendUrl;
        this.currency = currency;
    }

    /** El importe sale del pedido guardado, nunca del cliente. */
    @PostMapping
    public UrlPaypalResponse createPayment(@RequestBody PaymentRequest request, Authentication authentication) {
        Order order = orderService.findById(request.orderId());
        currentUser.requireOwnerOrAdmin(authentication, order.getUserId());
        if (order.getOrderState() != OrderState.PENDING) {
            throw new IllegalArgumentException("El pedido no esta pendiente de pago");
        }
        orderService.checkStock(order);
        try {
            Payment payment = paypalService.createPayment(
                    order.getTotalOrderPrice(),
                    currency,
                    "Pedido " + order.getId(),
                    backendUrl + "/api/v1/payment/cancel",
                    backendUrl + "/api/v1/payment/success");
            for (Links link : payment.getLinks()) {
                if (link.getRel().equals("approval_url")) {
                    orderService.assignPaypalPayment(order.getId(), payment.getId());
                    return new UrlPaypalResponse(link.getHref());
                }
            }
        } catch (PayPalRESTException e) {
            log.error("Error al crear el pago del pedido {}", order.getId(), e);
        }
        throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "PayPal no pudo iniciar el pago");
    }

    @GetMapping("/success")
    public RedirectView paymentSuccess(@RequestParam("paymentId") String paymentId,
                                       @RequestParam("PayerID") String payerId) {
        try {
            Order order = orderService.findByPaypalPaymentId(paymentId);
            if (order.getOrderState() == OrderState.PENDING) {
                // Primero se confirma (reserva existencias) y despues se cobra: sin stock no hay cargo
                orderService.updateState(order.getId(), OrderState.CONFIRMED);
                boolean charged = false;
                try {
                    charged = "approved".equals(paypalService.executePayment(paymentId, payerId).getState());
                } finally {
                    if (!charged) {
                        orderService.updateState(order.getId(), OrderState.PENDING);
                    }
                }
                if (charged) {
                    return redirect("/payment/success?orderId=" + order.getId());
                }
            } else if (order.getOrderState() == OrderState.CONFIRMED) {
                return redirect("/payment/success?orderId=" + order.getId());
            }
        } catch (NotFoundException | OutOfStockException | PayPalRESTException e) {
            log.error("No se pudo completar el pago {}", paymentId, e);
        }
        return redirect("/payment/error");
    }

    @GetMapping("/cancel")
    public RedirectView paymentCancel() {
        return redirect("/payment/cancel");
    }

    private RedirectView redirect(String path) {
        return new RedirectView(frontendUrl + path);
    }
}
