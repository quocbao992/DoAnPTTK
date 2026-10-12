package vn.doan.service;

import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import jakarta.servlet.http.HttpSession;
import vn.doan.domain.Cart;
import vn.doan.domain.CartItem;
import vn.doan.domain.Product;
import vn.doan.dto.request.CartItemRequest;
import vn.doan.domain.Package;
import vn.doan.repository.ProductRepository;
import vn.doan.repository.PackageRepository;


@Service
public class CartService {
    @Autowired 
    private ProductService productService;
    @Autowired 
    private PackageService packageService;

    private final HttpSession session;
    private static final String CART_SESSION_KEY = "CURRENT_CART";

    // Constructor để Spring tự inject HttpSession
    public CartService(HttpSession session) {
        this.session = session;
    }

    /**
     * Tìm / Lấy giỏ hàng từ Session của người dùng hiện tại
     */
    public Cart getCart() {
        Cart cart = (Cart) session.getAttribute(CART_SESSION_KEY);
        
        // Nếu trong Session chưa có giỏ hàng thì tạo mới và lưu vào Session
        if (cart == null) {
            cart = new Cart();
            session.setAttribute(CART_SESSION_KEY, cart);
        }
        
        return cart;
    }

    public void addItem(CartItemRequest request) {
        if (request == null || request.getId() == null || request.getId().isBlank()) {
            throw new IllegalArgumentException("Ma san pham/goi tap khong duoc de trong!");
        }
        List<CartItem> items = getCart().getItems();

        if (request.isPackage()) {
            for (CartItem item : items) {
                if (item.isPackage() && item.getId().equals(request.getId())) return;  // gói chỉ mua 1
            }
            Package pkg = packageService.getActivePackageById(request.getId());
            items.add(new CartItem(pkg));
        } else {
            int qty = Math.max(request.getQuantity(), 1);               // chặn số lượng âm
            for (CartItem item : items) {
                if (!item.isPackage() && item.getId().equals(request.getId())) {
                    int newQty = item.getQuantity() + qty;
                    productService.getProductForPurchase(request.getId(), newQty);   // đủ kho?
                    item.setQuantity(newQty);
                    return;
                }
            }
            Product product = productService.getProductForPurchase(request.getId(), qty);
            items.add(new CartItem(product, qty));
        }
    }

    // 3. Cập nhật số lượng của một sản phẩm
    public void updateQuantity(String id, int quantity) {
        Cart cart = getCart();
        List<CartItem> items = cart.getItems();

        for (CartItem item : items) {
            if (item.getId().equals(id) && !item.isPackage()) {
                if (quantity <= 0) {
                    removeItem(id, false);
                } else {
                    productService.getProductForPurchase(id, quantity);
                    item.setQuantity(quantity);
                }
                return;
            }
        }
        throw new NoSuchElementException("San pham khong co trong gio hang: " + id);
    }

    // 4. Xóa một món ra khỏi giỏ
    public void removeItem(String id, boolean isPackage) {
        Cart cart = getCart();
        cart.getItems().removeIf(item -> item.getId().equals(id) && item.isPackage() == isPackage);
    }

    // 5. Xóa sạch giỏ hàng (Sau khi thanh toán thành công)
   public void clear() {
        Cart cart = getCart();
        cart.getItems().clear();
    }

    // 6. Tính tổng tiền tạm tính của cả giỏ hàng
    public long getTotalAmount() {
        Cart cart = getCart();
        long total = 0;
        for (CartItem item : cart.getItems()) {
            total += item.getSubTotal();
        }
        return total;
    }

    // 7. Đếm tổng số lượng món trong giỏ (dùng để hiện số đỏ nhỏ trên icon giỏ hàng)
    public int getTotalQuantity() {
        Cart cart = getCart();
        int count = 0;
        for (CartItem item : cart.getItems()) {
            count += item.getQuantity();
        }
        return count;
    }

}
