package vn.doan.service;

import java.util.List;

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
    private ProductRepository productRepository;
    @Autowired 
    private PackageRepository packageRepository;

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
        Cart cart = getCart();
        List<CartItem> items = cart.getItems();

        // 1. Nếu là Gói tập (Package)
        if (request.isPackage()) {
            for (CartItem item : items) {
                if (item.isPackage() && item.getPkg() != null 
                        && String.valueOf(item.getPkg().getId()).equals(request.getId())) {
                    // Gói tập đã có trong giỏ -> giữ nguyên số lượng 1
                    return;
                }
            }

            // Tìm thông tin gói từ DB và tạo CartItem mới
            
            String packageId = request.getId();
            Package pkg = packageRepository.findById(packageId)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy gói tập với ID: " + request.getId()));

            CartItem newItem = new CartItem();
            newItem.setPkg(pkg);
            newItem.setProduct(null);
            newItem.setQuantity(1); // Gói tập mặc định số lượng là 1
            items.add(newItem);

        // 2. Nếu là Sản phẩm thường (Product)
        } else {
            for (CartItem item : items) {
                if (!item.isPackage() && item.getProduct() != null 
                        && String.valueOf(item.getProduct().getId()).equals(request.getId())) {
                    // Đã có sản phẩm -> cộng dồn số lượng
                    item.setQuantity(item.getQuantity() + request.getQuantity());
                    return;
                }
            }

            // Tìm thông tin sản phẩm từ DB và tạo CartItem mới
            String productdId = request.getId();
            Product product = productRepository.findActiveByID(productdId)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm với ID: " + request.getId()));

            CartItem newItem = new CartItem();
            newItem.setProduct(product);
            newItem.setQuantity(request.getQuantity() > 0 ? request.getQuantity() : 1);
            newItem.setPkg(null);
            items.add(newItem);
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
                    item.setQuantity(quantity);
                }
                return;
            }
        }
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
