package vn.doan.domain;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

class PaymentTest {

    @Test
    void markPaidRequiresPaymentDate() {
        Payment payment = new Payment("PAY01", "O01", 100_000, "CASH", "PENDING", null);

        assertThrows(IllegalArgumentException.class, () -> payment.markPaid(null));
    }

    @Test
    void pendingPaymentCanBeMarkedPaid() {
        Payment payment = new Payment("PAY01", "O01", 100_000, "CASH", "PENDING", null);

        payment.markPaid(LocalDateTime.now());

        assertTrue(payment.isPaid());
        payment.validate();
    }
}
