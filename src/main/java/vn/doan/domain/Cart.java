package vn.doan.domain;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Cart implements Serializable {
    private static final long serialVersionUID = 1L;

    private List<CartItem> items = new ArrayList<>();

    public Cart() {
    }

    // 1. Lấy danh sách các món trong giỏ
    public List<CartItem> getItems() {
        return items;
    }

    // 2. Thêm món vào giỏ
    public void addItem(CartItem newItem) {
        for (CartItem item : items) {
            if (item.isPackage() && newItem.isPackage()) {
                if (item.getPkg().getId().equals(newItem.getPkg().getId())) {
                    // Đã có gói tập này trong giỏ -> giữ nguyên số lượng 1
                    return;
                }
            } else if (!item.isPackage() && !newItem.isPackage()) {
                if (item.getProduct().getId().equals(newItem.getProduct().getId())) {
                    // Đã có sản phẩm này -> cộng dồn số lượng
                    item.setQuantity(item.getQuantity() + newItem.getQuantity());
                    return;
                }
            }
        }
        items.add(newItem);
    }

    // 3. Cập nhật số lượng của một sản phẩm
    public void updateQuantity(String id, int quantity) {
        for (CartItem item : items) {
            if (item.getId().equals(id) && !item.isPackage()) {
                if (quantity <= 0) {
                    removeItem(id, false);
                } else {
                    item.setQuantity(quantity);
                }
                return;
            }
        }
    }

    // 4. Xóa một món ra khỏi giỏ
    public void removeItem(String id, boolean isPackage) {
        items.removeIf(item -> item.getId().equals(id) && item.isPackage() == isPackage);
    }

    // 5. Xóa sạch giỏ hàng (Sau khi thanh toán thành công)
    public void clear() {
        items.clear();
    }

    // 6. Tính tổng tiền tạm tính của cả giỏ hàng
    public long getTotalAmount() {
        long total = 0;
        for (CartItem item : items) {
            total += item.getSubTotal();
        }
        return total;
    }

    // 7. Đếm tổng số lượng món trong giỏ (dùng để hiện số đỏ nhỏ trên icon giỏ hàng)
    public int getTotalQuantity() {
        int count = 0;
        for (CartItem item : items) {
            count += item.getQuantity();
        }
        return count;
    }
}