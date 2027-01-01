package com.yuhecom.shopecom.service;

import com.yuhecom.shopecom.entity.Order;
import com.yuhecom.shopecom.entity.Payment;
import com.yuhecom.shopecom.service.impl.VnPayServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

class VnPayServiceImplTest {

    private static final String SECRET = "TESTSECRET0123456789";
    private static final String TMN = "TESTTMN1";
    private static final String TXN_REF = "20270101120000123456";

    private VnPayServiceImpl service;
    private Order order;

    @BeforeEach
    void setUp() {
        service = new VnPayServiceImpl(mock(com.yuhecom.shopecom.repository.PaymentRepository.class));
        ReflectionTestUtils.setField(service, "vnpHashSecret", SECRET);
        ReflectionTestUtils.setField(service, "vnpTmnCode", TMN);
        ReflectionTestUtils.setField(service, "vnpPayUrl", "https://sandbox.vnpayment.vn/paymentv2/vpcpay.html");
        ReflectionTestUtils.setField(service, "vnpReturnUrl", "http://localhost:8080/api/orders/vnpay-return");

        Payment payment = Payment.builder()
                .paymentMethod("VNPAY")
                .amount(new BigDecimal("150000"))
                .vnpayTxnRef(TXN_REF)
                .build();
        order = Order.builder()
                .id(UUID.randomUUID())
                .totalAmount(new BigDecimal("150000"))
                .paymentMethod("VNPAY")
                .payment(payment)
                .build();
        payment.setOrder(order);
    }

    private Map<String, String> signedParams() throws Exception {
        Map<String, String> params = new TreeMap<>();
        params.put("vnp_Version", "2.1.0");
        params.put("vnp_Command", "pay");
        params.put("vnp_TmnCode", TMN);
        params.put("vnp_Amount", "15000000");
        params.put("vnp_CurrCode", "VND");
        params.put("vnp_TxnRef", TXN_REF);
        params.put("vnp_OrderInfo", "ORDER_ID_" + order.getId());
        params.put("vnp_OrderType", "other");
        params.put("vnp_Locale", "vn");
        params.put("vnp_ReturnUrl", "http://localhost:8080/api/orders/vnpay-return");
        params.put("vnp_IpAddr", "127.0.0.1");
        params.put("vnp_ResponseCode", "00");
        params.put("vnp_TransactionNo", "12345678");

        StringBuilder data = new StringBuilder();
        params.forEach((k, v) -> data.append(k).append('=')
                .append(URLEncoder.encode(v, StandardCharsets.UTF_8)).append('&'));
        data.setLength(data.length() - 1);

        Mac mac = Mac.getInstance("HmacSHA512");
        mac.init(new SecretKeySpec(SECRET.getBytes(StandardCharsets.UTF_8), "HmacSHA512"));
        StringBuilder hash = new StringBuilder();
        for (byte b : mac.doFinal(data.toString().getBytes(StandardCharsets.UTF_8))) {
            hash.append(String.format("%02x", b));
        }
        params.put("vnp_SecureHash", hash.toString());
        return params;
    }

    @Test
    void validateReturn_acceptsValidSignatureAndDoesNotMutateParams() throws Exception {
        Map<String, String> params = signedParams();
        assertTrue(service.validateReturn(params));
        assertTrue(params.containsKey("vnp_SecureHash"), "input map must not be mutated");
    }

    @Test
    void validateReturn_rejectsTamperedAmount() throws Exception {
        Map<String, String> params = signedParams();
        params.put("vnp_Amount", "100");
        assertFalse(service.validateReturn(params));
    }

    @Test
    void verifyReturnAmount_acceptsMatchingAmountAndTxnRef() throws Exception {
        assertTrue(service.verifyReturnAmount(signedParams(), order));
    }

    @Test
    void verifyReturnAmount_rejectsWrongTxnRef() throws Exception {
        Map<String, String> params = signedParams();
        params.put("vnp_TxnRef", "00000000000000000000");
        assertFalse(service.verifyReturnAmount(params, order));
    }

    @Test
    void verifyReturnAmount_rejectsWrongAmount() throws Exception {
        Map<String, String> params = signedParams();
        params.put("vnp_Amount", "999");
        assertFalse(service.verifyReturnAmount(params, order));
    }

    @Test
    void createPaymentUrl_producesSignedSandboxUrl() {
        String url = service.createPaymentUrl(order, "127.0.0.1");
        assertTrue(url.startsWith("https://sandbox.vnpayment.vn/paymentv2/vpcpay.html?"));
        assertTrue(url.contains("vnp_SecureHash="));
        assertTrue(url.contains("vnp_Amount=15000000"));
    }
}
