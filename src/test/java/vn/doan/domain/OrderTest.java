package vn.doan.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

class OrderTest {

    @Test
    void addItemCalculatesTotalAndProtectsItemsList() {
        Order order = new Order("O01", "C01", 0, "PENDING", LocalDateTime.now());
        OrderItem item = new OrderItem("I01", "O01", null, "SP01", 2, 100_000);

        order.addItem(item);

        assertEquals(200_000, order.getTotalAmount());
        assertEquals(1, order.getItems().size());
        assertThrows(UnsupportedOperationException.class, () -> order.getItems().clear());
    }

    @Test
    void packageItemMustHaveQuantityOne() {
        assertThrows(IllegalStateException.class,
                () -> new OrderItem("I01", "O01", "P01", null, 2, 450_000));
    }

    @Test
    void completedOrderCannotBeCancelled() {
        Order order = new Order("O01", "C01", 0, "COMPLETED", LocalDateTime.now());

        assertThrows(IllegalStateException.class, order::cancel);
    }
}
