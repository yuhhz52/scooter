package com.yuhecom.shopecom.service.impl;

import com.yuhecom.shopecom.auth.dto.OrderResponse;
import com.yuhecom.shopecom.auth.entity.User;
import com.yuhecom.shopecom.auth.repository.UsersRepository;
import com.yuhecom.shopecom.auth.service.EmailService;
import com.yuhecom.shopecom.config.AppProperties;
import com.yuhecom.shopecom.dto.*;
import com.yuhecom.shopecom.entity.*;
import com.yuhecom.shopecom.exception.AppException;
import com.yuhecom.shopecom.exception.BusinessException;
import com.yuhecom.shopecom.exception.ErrorCode;
import com.yuhecom.shopecom.mapper.OrderMapper;
import com.yuhecom.shopecom.repository.OrderRepository;
import com.yuhecom.shopecom.service.CartCheckoutService;
import com.yuhecom.shopecom.service.CouponService;
import com.yuhecom.shopecom.service.DirectCheckoutService;
import com.yuhecom.shopecom.service.OrderService;
import com.yuhecom.shopecom.service.ProductService;
import com.yuhecom.shopecom.service.VnPayService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.security.Principal;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final UsersRepository userRepository;
    private final ProductService productService;
    private final VnPayService vnPayService;
    private final EmailService emailService;
    private final OrderMapper orderMapper;
    private final AppProperties appProperties;
    private final com.yuhecom.shopecom.repository.ProductVariantRepository productVariantRepository;
    private final CouponService couponService;
    private final CartCheckoutService cartCheckoutService;
    private final DirectCheckoutService directCheckoutService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderResponse createOrder(OrderRequest request, Principal principal, HttpServletRequest httpRequest) throws Exception {
        User user = userRepository.findByEmailForProfile(principal.getName())
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND, "User not found"));

        Address address = user.getAddressList().stream()
                .filter(a -> request.getAddressId().equals(a.getId()))
                .findFirst()
                .orElseThrow(() -> new BusinessException(ErrorCode.ADDRESS_NOT_FOUND, "Address not found"));

        List<OrderItem> orderItems = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;

        Order order = Order.builder()
                .user(user)
                .address(address)
                .totalAmount(BigDecimal.ZERO)
                .orderDate(LocalDateTime.now())
                .discount(BigDecimal.ZERO)
                .paymentMethod(request.getPaymentMethod())
                .orderStatus(OrderStatus.PENDING)
                .orderDisplayCode(generateDisplayCode())
                .build();

        for (OrderItemRequest itemReq : request.getOrderItemRequest()) {
            Product product = productService.fetchProductById(itemReq.getProductId());
            ProductVariant variant = productVariantRepository.findWithLockingById(itemReq.getProductVariantId())
                    .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_VARIANT_NOT_FOUND, 
                            "Variant not found: " + itemReq.getProductVariantId()));

            if (!variant.getProduct().getId().equals(product.getId())) {
                throw new BusinessException(ErrorCode.BAD_REQUEST, "Product variant does not belong to product");
            }

            // ATOMIC STOCK DEDUCTION - prevents race conditions
            int rowsAffected = productVariantRepository.deductStock(variant.getId(), itemReq.getQuantity());
            if (rowsAffected == 0) {
                throw new BusinessException(ErrorCode.OUT_OF_STOCK, 
                        "Insufficient stock for variant: " + variant.getVariantName());
            }

            // Re-fetch variant to get updated state for price calculation
            variant = productVariantRepository.findById(itemReq.getProductVariantId())
                    .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_VARIANT_NOT_FOUND, 
                            "Variant not found after stock deduction: " + itemReq.getProductVariantId()));

            BigDecimal unitPrice = product.getSalePrice() != null ? product.getSalePrice() : product.getPrice();
            BigDecimal additionalPrice = variant.getAdditionalPrice() == null ? BigDecimal.ZERO : variant.getAdditionalPrice();
            BigDecimal itemPrice = unitPrice.add(additionalPrice);
            totalAmount = totalAmount.add(itemPrice.multiply(BigDecimal.valueOf(itemReq.getQuantity())));

            orderItems.add(OrderItem.builder()
                    .product(product)
                    .productVariant(variant)
                    .quantity(itemReq.getQuantity())
                    .itemPrice(itemPrice)
                    .order(order)
                    .build());
        }

        order.setOrderItemList(orderItems);
        order.setTotalAmount(totalAmount);

        Payment payment = new Payment();
        payment.setPaymentStatus(PaymentStatus.PENDING);
        payment.setPaymentDate(LocalDateTime.now());
        payment.setOrder(order);
        payment.setAmount(totalAmount);
        payment.setPaymentMethod(request.getPaymentMethod());
        order.setPayment(payment);

        Order savedOrder = orderRepository.save(order);
        log.info("Order created id={} method={} totalAmount={}", 
                savedOrder.getId(), request.getPaymentMethod(), totalAmount);

        // Send order confirmation email (async, fire-and-forget)
        try {
            if (user != null) {
                emailService.sendOrderConfirmation(user, savedOrder);
            }
        } catch (Exception e) {
            log.warn("Failed to dispatch order confirmation email for orderId={}", savedOrder.getId(), e);
        }

        OrderResponse response = OrderResponse.builder()
                .paymentMethod(request.getPaymentMethod())
                .orderId(savedOrder.getId())
                .build();

        if ("CARD".equals(request.getPaymentMethod())) {
            throw new AppException(ErrorCode.BAD_REQUEST,
                    "CARD payment is no longer supported. Use VNPAY or COD.");
        } else if ("VNPAY".equals(request.getPaymentMethod())) {
            Map<String, String> credentials = new HashMap<>();
            credentials.put("paymentUrl", vnPayService.createPaymentUrl(order, getClientIp(httpRequest)));
            response.setCredentials(credentials);
        }

        return response;
    }

    /**
     * Cart-based checkout. Delegates to {@link CartCheckoutService} so the
     * cart flow logic lives in exactly one place. Kept on OrderService for
     * backward compatibility with existing {@code POST /api/orders/checkout}.
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderResponse checkoutFromCart(CheckoutRequest request, Principal principal, HttpServletRequest httpRequest) throws Exception {
        return cartCheckoutService.checkout(request, principal.getName(), getClientIp(httpRequest));
    }

    /**
     * Buy Now / direct checkout. Delegates to {@link DirectCheckoutService}.
     * This flow NEVER touches the cart. Kept on OrderService for backward
     * compatibility with existing {@code POST /api/orders/direct}.
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderResponse directCheckout(DirectCheckoutRequest request, Principal principal, HttpServletRequest httpRequest) throws Exception {
        return directCheckoutService.checkout(request, principal.getName(), getClientIp(httpRequest));
    }

    @Override
    @Transactional(readOnly = true)
    public boolean validateVnPayReturn(Map<String, String> params) {
        return vnPayService.validateReturn(params);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String buildVnPayRedirectUrl(Map<String, String> params) {
        VnpayOutcome outcome;
        try {
            outcome = processVnpayCallback(params);
        } catch (Exception e) {
            log.error("VNPay return handling failed", e);
            return buildRedirectUrl(null, "fail", "Payment processing error");
        }
        return switch (outcome.result()) {
            case SUCCESS, ALREADY_COMPLETED -> buildRedirectUrl(outcome.orderId(), "success", null);
            case INVALID_SIGNATURE -> buildRedirectUrl(outcome.orderId(), "fail", "Invalid signature");
            case INVALID_AMOUNT -> buildRedirectUrl(outcome.orderId(), "fail", "Amount mismatch");
            case ORDER_NOT_FOUND -> buildRedirectUrl(null, "fail", "Order not found");
            default -> buildRedirectUrl(outcome.orderId(), "fail", null);
        };
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, String> handleVnPayIpn(Map<String, String> params) {
        VnpayOutcome outcome;
        try {
            outcome = processVnpayCallback(params);
        } catch (Exception e) {
            log.error("VNPay IPN handling failed", e);
            return Map.of("RspCode", "99", "Message", "Unknown error");
        }
        return switch (outcome.result()) {
            case SUCCESS -> Map.of("RspCode", "00", "Message", "Confirm Success");
            case ALREADY_COMPLETED, ALREADY_FAILED ->
                    Map.of("RspCode", "02", "Message", "Order already confirmed");
            case ORDER_NOT_FOUND -> Map.of("RspCode", "01", "Message", "Order not found");
            case INVALID_SIGNATURE -> Map.of("RspCode", "97", "Message", "Invalid signature");
            case INVALID_AMOUNT -> Map.of("RspCode", "04", "Message", "Invalid amount");
            case FAILED -> Map.of("RspCode", "00", "Message", "Confirm Success");
        };
    }

    private enum VnpayResult {
        SUCCESS, FAILED, ALREADY_COMPLETED, ALREADY_FAILED,
        INVALID_SIGNATURE, INVALID_AMOUNT, ORDER_NOT_FOUND
    }

    private record VnpayOutcome(VnpayResult result, String orderId) {
    }

    /**
     * Shared RETURN/IPN processing. The signature is verified BEFORE any
     * state is mutated, amount + txnRef are checked next, and an already
     * processed payment is never mutated again (no double stock restore,
     * no duplicate email) — so browser refresh / IPN retries are safe.
     */
    private VnpayOutcome processVnpayCallback(Map<String, String> params) {
        String orderId = extractOrderIdOrNull(params.get("vnp_OrderInfo"));

        if (!validateVnPayReturn(params)) {
            log.warn("VNPay callback invalid signature orderId={}", orderId);
            return new VnpayOutcome(VnpayResult.INVALID_SIGNATURE, orderId);
        }

        if (orderId == null) {
            log.warn("VNPay callback missing/invalid vnp_OrderInfo: {}", params.get("vnp_OrderInfo"));
            return new VnpayOutcome(VnpayResult.ORDER_NOT_FOUND, null);
        }

        Order order = orderRepository.findById(UUID.fromString(orderId)).orElse(null);
        if (order == null) {
            log.warn("VNPay callback order not found: {}", orderId);
            return new VnpayOutcome(VnpayResult.ORDER_NOT_FOUND, orderId);
        }

        Payment payment = order.getPayment();
        if (payment != null && payment.getPaymentStatus() != PaymentStatus.PENDING) {
            log.info("VNPay callback for already-processed orderId={} status={}",
                    orderId, payment.getPaymentStatus());
            return new VnpayOutcome(
                    payment.getPaymentStatus() == PaymentStatus.COMPLETED
                            ? VnpayResult.ALREADY_COMPLETED
                            : VnpayResult.ALREADY_FAILED,
                    orderId);
        }

        if (!vnPayService.verifyReturnAmount(params, order)) {
            log.warn("VNPay callback amount/txnRef mismatch for orderId={}", orderId);
            return new VnpayOutcome(VnpayResult.INVALID_AMOUNT, orderId);
        }

        boolean success = "00".equals(params.get("vnp_ResponseCode"));
        applyVnpayOutcome(order, payment, params, success);

        return new VnpayOutcome(success ? VnpayResult.SUCCESS : VnpayResult.FAILED, orderId);
    }

    private void applyVnpayOutcome(Order order, Payment payment,
                                   Map<String, String> params, boolean success) {
        payment.setVnpayTransactionNo(params.get("vnp_TransactionNo"));
        payment.setVnpayResponseCode(params.get("vnp_ResponseCode"));
        if (success) {
            payment.setPaymentStatus(PaymentStatus.COMPLETED);
            order.setOrderStatus(OrderStatus.IN_PROGRESS);
        } else {
            payment.setPaymentStatus(PaymentStatus.FAILED);
            order.setOrderStatus(OrderStatus.CANCELLED);
        }
        orderRepository.save(order);
        log.info("VNPay order status updated orderId={} success={} txnNo={}",
                order.getId(), success, params.get("vnp_TransactionNo"));

        if (!success) {
            restoreOrderStock(order.getId());
        }

        try {
            User user = order.getUser();
            if (user != null) {
                if (success) {
                    emailService.sendOrderConfirmation(user, order);
                } else {
                    emailService.sendPaymentFailure(user, order, "VNPay payment failed");
                }
            }
        } catch (Exception e) {
            log.warn("Email notification dispatch failed for orderId={}", order.getId(), e);
        }
    }

    private String extractOrderIdOrNull(String orderInfo) {
        if (orderInfo == null || !orderInfo.startsWith("ORDER_ID_")) {
            return null;
        }
        String candidate = orderInfo.substring("ORDER_ID_".length());
        try {
            UUID.fromString(candidate);
            return candidate;
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    /**
     * Builds the FE redirect target after a payment provider returns control
     * to the backend. The URL is the OrderConfirmed page with the orderId
     * as a path parameter. Optional status / error are passed as query
     * parameters so the FE can render success vs. failure states.
     */
    private String buildRedirectUrl(String orderId, String status, String error) {
        String base = appProperties.getOrderConfirmedUrl();
        if (orderId == null || orderId.isBlank()) {
            // Without an order id we can't deep-link; send user to a neutral page.
            return appProperties.getOrderConfirmedUrl().replaceFirst("/order-confirmed.*", "/account-details/orders");
        }
        StringBuilder url = new StringBuilder(base);
        if (!base.endsWith("/")) {
            url.append('/');
        }
        url.append(orderId);
        if (status != null && !status.isBlank()) {
            url.append("?status=").append(status);
            if (error != null && !error.isBlank()) {
                url.append("&error=").append(error);
            }
        } else if (error != null && !error.isBlank()) {
            url.append("?error=").append(error);
        }
        return url.toString();
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderDetails> getOrdersByUser(String name) {
        User user = userRepository.findByEmailForProfile(name)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND, "User not found"));

        List<Order> orders = orderRepository.findByUserWithItems(user);

        return orders.stream().map(orderMapper::toDto).toList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean cancelOrder(UUID id, Principal principal) {
        User user = userRepository.findByEmailForAuth(principal.getName())
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND, "User not found"));

        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.ORDER_NOT_FOUND, "Order not found: " + id));

        // Verify ownership
        if (!order.getUser().getId().equals(user.getId())) {
            throw new AppException(ErrorCode.FORBIDDEN, "Order does not belong to user");
        }

        // Check if already cancelled
        if (order.getOrderStatus() == OrderStatus.CANCELLED) {
            log.warn("Order {} is already cancelled", id);
            return false;
        }

        // Business rules: Cannot cancel orders that are already in progress or beyond
        if (order.getOrderStatus() == OrderStatus.IN_PROGRESS ||
            order.getOrderStatus() == OrderStatus.SHIPPED ||
            order.getOrderStatus() == OrderStatus.DELIVERED) {
            throw new AppException(ErrorCode.BAD_REQUEST,
                    "Orders that are being processed, shipped, or delivered cannot be cancelled. Please contact support.");
        }

        // Check payment status for prepaid orders
        Payment payment = order.getPayment();
        PaymentStatus paymentStatus = payment != null ? payment.getPaymentStatus() : PaymentStatus.PENDING;

        // For prepaid orders (VNPAY) with completed payment, need refund first
        if ("VNPAY".equals(order.getPaymentMethod())) {
            if (paymentStatus == PaymentStatus.COMPLETED) {
                throw new AppException(ErrorCode.BAD_REQUEST,
                        "This order has been paid. Please request a refund first, then cancel. Contact support for assistance.");
            }
            if (paymentStatus == PaymentStatus.REFUNDED) {
                // Already refunded, can cancel normally
                log.info("Order {} payment already refunded, proceeding with cancellation", id);
            }
        }

        // COD orders can only be cancelled while payment is still pending
        if ("COD".equals(order.getPaymentMethod()) && paymentStatus == PaymentStatus.COMPLETED) {
            throw new AppException(ErrorCode.BAD_REQUEST,
                    "COD order payment has been collected. Please contact support for assistance.");
        }

        // Restore stock (atomic operation)
        if (order.getOrderItemList() != null) {
            for (OrderItem item : order.getOrderItemList()) {
                ProductVariant variant = item.getProductVariant();
                if (variant != null) {
                    productVariantRepository.restoreStock(variant.getId(), item.getQuantity());
                    log.info("Restored stock for variant {}: +{} units", variant.getId(), item.getQuantity());
                }
            }
        }

        // Update order status
        order.setOrderStatus(OrderStatus.CANCELLED);
        orderRepository.save(order);
        log.info("Order cancelled id={} by user={}", id, user.getEmail());

        // Send cancellation notification
        if (order.getUser() != null) {
            emailService.sendOrderCancellationNotice(order.getUser(), order);
        }
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void restoreOrderStock(UUID orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ORDER_NOT_FOUND, "Order not found: " + orderId));

        if (order.getOrderItemList() != null) {
            for (OrderItem item : order.getOrderItemList()) {
                ProductVariant variant = item.getProductVariant();
                if (variant != null) {
                    productVariantRepository.restoreStock(variant.getId(), item.getQuantity());
                    log.info("Restored stock for order {} variant {}: +{} units",
                            orderId, variant.getId(), item.getQuantity());
                }
            }
        }
    }

    @Override
    @Transactional(readOnly = true)
    public PagingResult<OrderDetails> getOrdersPage(Pageable pageable) {
        Page<Order> orders = orderRepository.findAll(pageable);
        List<OrderDetails> items = orders.map(orderMapper::toDto).getContent();
        return new PagingResult<>(items, buildContentRange(pageable, items.size(), orders.getTotalElements()));
    }

    private String buildContentRange(Pageable pageable, int itemCount, long totalElements) {
        int start = pageable.getPageNumber() * pageable.getPageSize();
        int end = totalElements == 0 ? 0 : Math.min(start + itemCount - 1, (int) totalElements - 1);
        return String.format("orders %d-%d/%d", start, end, totalElements);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<OrderDetails> getAllOrders(Pageable pageable) {
        return orderRepository.findAll(pageable).map(orderMapper::toDto);
    }

    // ── Private helpers ───────────────────────────────────────────────────────

    private String generateDisplayCode() {
        return "ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    private String getClientIp(HttpServletRequest httpRequest) {
        if (httpRequest == null) {
            return null;
        }
        String xForwardedFor = httpRequest.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isBlank()) {
            return xForwardedFor.split(",")[0].trim();
        }
        String xRealIp = httpRequest.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isBlank()) {
            return xRealIp;
        }
        return httpRequest.getRemoteAddr();
    }

    @Override
    @Transactional(readOnly = true)
    public OrderDetails getOrderById(UUID id, String userEmail) {
        User user = userRepository.findByEmailForProfile(userEmail)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND, "User not found"));

        Order order = orderRepository.findByIdWithItems(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.ORDER_NOT_FOUND, "Order not found: " + id));

        // Verify ownership
        if (!order.getUser().getId().equals(user.getId())) {
            throw new AppException(ErrorCode.FORBIDDEN, "You do not have permission to view this order");
        }

        return orderMapper.toDto(order);
    }
}
