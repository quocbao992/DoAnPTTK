package vn.doan.service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.servlet.http.HttpSession;
import vn.doan.domain.Cart;
import vn.doan.domain.CartItem;
import vn.doan.domain.Customer;
import vn.doan.domain.Package;
import vn.doan.domain.Product;
import vn.doan.dto.request.CartItemRequest;
import vn.doan.repository.CartRepository;
import vn.doan.repository.CustomerRepo;



@Service
public class CartService {
    @Autowired
    private ProductService productService;
    @Autowired
    private PackageService packageService;
    @Autowired(required = false)
    private CartRepository cartRepository;
    @Autowired(required = false)
    private CustomerRepo customerRepo;

    private final HttpSession session;
    private static final String CART_SESSION_KEY = "CURRENT_CART";

    public CartService(HttpSession session) {
        this.session = session;
    }

    private String resolveCustomerId(String customerOrUserId) {
        if (cartRepository == null || customerOrUserId == null || customerOrUserId.isBlank()) {
            return null;
        }
        String trimmed = customerOrUserId.trim();
        if (customerRepo == null) {
            return trimmed;
        }
        Optional<Customer> byId = customerRepo.findById(trimmed);
        if (byId.isPresent()) {
            return byId.get().getId();
        }
        Optional<Customer> byUserId = customerRepo.findByUserId(trimmed);
        return byUserId.map(Customer::getId).orElse(null);
    }

    private String resolveCurrentSessionUserId() {
        if (session == null) {
            return null;
        }
        Object attr = session.getAttribute("CURRENT_USER_ID");
        return attr != null ? attr.toString() : null;
    }

    public Cart getCart() {
        return getCart(resolveCurrentSessionUserId());
    }

    public Cart getCart(String customerOrUserId) {
        String customerId = resolveCustomerId(customerOrUserId);
        if (customerId != null) {
            Cart cart = new Cart();
            cart.getItems().addAll(cartRepository.findItemsByCustomerId(customerId));
            return cart;
        }
        Cart cart = (Cart) session.getAttribute(CART_SESSION_KEY);
        if (cart == null) {
            cart = new Cart();
            session.setAttribute(CART_SESSION_KEY, cart);
        }
        return cart;
    }

    public void addItem(CartItemRequest request) {
        addItem(resolveCurrentSessionUserId(), request);
    }

    @Transactional
    public void addItem(String customerOrUserId, CartItemRequest request) {
        if (request == null || request.getId() == null || request.getId().isBlank()) {
            throw new IllegalArgumentException("Mã sản phẩm/gói tập không được để trống!");
        }
        String customerId = resolveCustomerId(
                customerOrUserId != null && !customerOrUserId.isBlank() ? customerOrUserId : request.getCustomerId()
        );
        if (customerId != null) {
            String cartId = cartRepository.getOrCreateCartId(customerId);
            if (request.isPackage()) {
                if (cartRepository.existsPackageInCart(cartId, request.getId())) {
                    return;
                }
                packageService.getActivePackageById(request.getId());
                cartRepository.addPackageItem(cartId, request.getId());
            } else {
                if (request.getQuantity() <= 0) {
                    throw new IllegalArgumentException("Số lượng sản phẩm phải lớn hơn 0!");
                }
                int qty = request.getQuantity();
                int currentQty = cartRepository.findProductQuantity(cartId, request.getId()).orElse(0);
                int newQty = currentQty + qty;
                productService.getProductForPurchase(request.getId(), newQty);
                cartRepository.addOrUpdateProductItem(cartId, request.getId(), newQty);
            }
            return;
        }

        List<CartItem> items = getCart((String) null).getItems();
        if (request.isPackage()) {
            for (CartItem item : items) {
                if (item.isPackage() && item.getId().equals(request.getId())) return;
            }
            Package pkg = packageService.getActivePackageById(request.getId());
            items.add(new CartItem(pkg));
        } else {
            if (request.getQuantity() <= 0) {
                throw new IllegalArgumentException("Số lượng sản phẩm phải lớn hơn 0!");
            }
            int qty = request.getQuantity();
            for (CartItem item : items) {
                if (!item.isPackage() && item.getId().equals(request.getId())) {
                    int newQty = item.getQuantity() + qty;
                    productService.getProductForPurchase(request.getId(), newQty);
                    item.setQuantity(newQty);
                    return;
                }
            }
            Product product = productService.getProductForPurchase(request.getId(), qty);
            items.add(new CartItem(product, qty));
        }
    }

    public void updateQuantity(String id, int quantity) {
        updateQuantity(resolveCurrentSessionUserId(), id, quantity, null);
    }

    @Transactional
    public void updateQuantity(String customerOrUserId, String id, int quantity, Boolean isPackage) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Mã sản phẩm không được để trống!");
        }
        String customerId = resolveCustomerId(customerOrUserId);
        if (customerId != null) {
            String cartId = cartRepository.getOrCreateCartId(customerId);
            List<CartItem> items = cartRepository.findItemsByCustomerId(customerId);
            for (CartItem item : items) {
                if (item.getId().equals(id) && (isPackage == null || item.isPackage() == isPackage)) {
                    if (item.isPackage()) {
                        if (quantity <= 0) {
                            cartRepository.removeItem(cartId, id, true);
                        } else if (quantity > 1) {
                            throw new IllegalArgumentException("Gói tập chỉ có thể mua với số lượng 1!");
                        }
                        return;
                    }
                    if (quantity <= 0) {
                        cartRepository.removeItem(cartId, id, false);
                    } else {
                        productService.getProductForPurchase(id, quantity);
                        cartRepository.updateProductQuantity(cartId, id, quantity);
                    }
                    return;
                }
            }
            throw new NoSuchElementException("Sản phẩm không có trong giỏ hàng: " + id);
        }

        Cart cart = getCart((String) null);
        List<CartItem> items = cart.getItems();
        for (CartItem item : items) {
            if (item.getId().equals(id) && (isPackage == null || item.isPackage() == isPackage)) {
                if (item.isPackage()) {
                    if (quantity <= 0) {
                        removeItem((String) null, id, true);
                    } else if (quantity > 1) {
                        throw new IllegalArgumentException("Gói tập chỉ có thể mua với số lượng 1!");
                    }
                    return;
                }
                if (quantity <= 0) {
                    removeItem((String) null, id, false);
                } else {
                    productService.getProductForPurchase(id, quantity);
                    item.setQuantity(quantity);
                }
                return;
            }
        }
        throw new NoSuchElementException("Sản phẩm không có trong giỏ hàng: " + id);
    }

    public void removeItem(String id, boolean isPackage) {
        removeItem(resolveCurrentSessionUserId(), id, isPackage);
    }

    @Transactional
    public void removeItem(String customerOrUserId, String id, boolean isPackage) {
        String customerId = resolveCustomerId(customerOrUserId);
        if (customerId != null) {
            cartRepository.findCartIdByCustomerId(customerId)
                    .ifPresent(cartId -> cartRepository.removeItem(cartId, id, isPackage));
            return;
        }
        Cart cart = getCart((String) null);
        cart.getItems().removeIf(item -> item.getId().equals(id) && item.isPackage() == isPackage);
    }

    public void clear() {
        clear(resolveCurrentSessionUserId());
    }

    @Transactional
    public void clear(String customerOrUserId) {
        String customerId = resolveCustomerId(customerOrUserId);
        if (customerId != null) {
            cartRepository.clearCart(customerId);
            return;
        }
        Cart cart = getCart((String) null);
        cart.getItems().clear();
    }

    public long getTotalAmount() {
        return getTotalAmount(resolveCurrentSessionUserId());
    }

    public long getTotalAmount(String customerOrUserId) {
        Cart cart = getCart(customerOrUserId);
        long total = 0;
        for (CartItem item : cart.getItems()) {
            total += item.getSubTotal();
        }
        return total;
    }

    public int getTotalQuantity() {
        return getTotalQuantity(resolveCurrentSessionUserId());
    }

    public int getTotalQuantity(String customerOrUserId) {
        Cart cart = getCart(customerOrUserId);
        int count = 0;
        for (CartItem item : cart.getItems()) {
            count += item.getQuantity();
        }
        return count;
    }
}
