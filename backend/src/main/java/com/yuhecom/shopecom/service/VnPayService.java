package com.yuhecom.shopecom.service;

import com.yuhecom.shopecom.entity.Order;

import java.util.Map;

/**
 * VNPay payment integration.
 *
 * <p>{@link #validateReturn(Map)} verifies the {@code vnp_SecureHash}
 * signature. It does <b>not</b> mutate the given parameter map, so callers
 * can safely reuse the same map afterwards.
 *
 * <p>{@link #verifyReturnAmount(Map, Order)} additionally checks that the
 * returned amount, {@code vnp_TxnRef} and merchant code all match the
 * stored order/payment. It is a pure check — it does not persist anything.
 * Callers must verify the signature <b>first</b> and only mutate state
 * after both checks pass.
 */
public interface VnPayService {

    String createPaymentUrl(Order order, String clientIp);

    boolean validateReturn(Map<String, String> params);

    boolean verifyReturnAmount(Map<String, String> params, Order order);
}
