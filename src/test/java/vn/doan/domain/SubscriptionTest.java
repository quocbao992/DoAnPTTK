package vn.doan.domain;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

class SubscriptionTest {

    @Test
    void activeCheckRejectsNullTime() {
        LocalDateTime start = LocalDateTime.now();
        Subscription subscription = new Subscription(
                "S01", "C01", "P01", start, start.plusDays(30), "ACTIVE");

        assertThrows(IllegalArgumentException.class, () -> subscription.isActiveAt(null));
    }

    @Test
    void activeSubscriptionCanBeRenewed() {
        LocalDateTime start = LocalDateTime.now();
        Subscription subscription = new Subscription(
                "S01", "C01", "P01", start, start.plusDays(30), "ACTIVE");

        subscription.renew(30);

        assertTrue(subscription.isActiveAt(start.plusDays(45)));
        subscription.validate();
    }
}
