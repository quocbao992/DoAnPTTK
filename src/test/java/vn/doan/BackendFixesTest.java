package vn.doan;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import vn.doan.config.GlobalExceptionHandler;
import vn.doan.config.InsufficientStockException;
import vn.doan.config.UnauthorizedException;
import vn.doan.controller.AuthController;
import vn.doan.controller.CartController;
import vn.doan.controller.CustomerController;
import vn.doan.controller.InvoiceController;
import vn.doan.controller.OrderController;
import vn.doan.controller.PaymentController;
import vn.doan.controller.ProductController;
import vn.doan.controller.SubscriptionController;
import vn.doan.domain.CartItem;
import vn.doan.domain.Customer;
import vn.doan.domain.Invoices;
import vn.doan.domain.Order;
import vn.doan.domain.OrderItem;
import vn.doan.domain.Package;
import vn.doan.domain.Payment;
import vn.doan.domain.Product;
import vn.doan.domain.Subscription;
import vn.doan.domain.User;
import vn.doan.domain.enums.OrderStatus;
import vn.doan.domain.enums.PaymentMethod;
import vn.doan.domain.enums.PaymentStatus;
import vn.doan.domain.enums.SubscriptionStatus;
import vn.doan.dto.request.CartItemRequest;
import vn.doan.dto.request.CustomerUpdateProfileRequest;
import vn.doan.dto.request.ProductRequest;
import vn.doan.dto.request.UserLoginRequest;
import vn.doan.dto.request.UserRegisterRequest;
import vn.doan.dto.response.PaymentUrlResponse;
import vn.doan.dto.response.ProductResponse;
import vn.doan.dto.response.UserResponse;
import vn.doan.repository.CartRepository;
import vn.doan.repository.CustomerRepo;
import vn.doan.repository.InvoicesRepository;
import vn.doan.repository.OrderRepository;
import vn.doan.repository.PackageRepository;
import vn.doan.repository.PaymentRepository;
import vn.doan.repository.ProductRepository;
import vn.doan.repository.SubscriptionRepository;
import vn.doan.repository.UserRepo;
import vn.doan.service.CartService;
import vn.doan.service.CustomerService;
import vn.doan.service.InvoiceService;
import vn.doan.service.OrderService;
import vn.doan.service.PackageService;
import vn.doan.service.PaymentService;
import vn.doan.service.ProductService;
import vn.doan.service.SubscriptionService;
import vn.doan.service.UserService;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class BackendFixesTest {

    private InMemoryUserRepo userRepo;
    private InMemoryCustomerRepo customerRepo;
    private InMemoryProductRepository productRepository;
    private InMemoryOrderRepository orderRepository;
    private InMemoryPaymentRepository paymentRepository;
    private InMemoryInvoicesRepository invoicesRepository;
    private InMemoryPackageRepository packageRepository;
    private InMemorySubscriptionRepository subscriptionRepository;
    private InMemoryCartRepository cartRepository;
    private StubJdbcTemplate jdbcTemplate;
    private StubInvoiceService invoiceService;
    private SubscriptionService subscriptionService;

    private PasswordEncoder passwordEncoder;
    private UserService userService;
    private CustomerService customerService;
    private ProductService productService;
    private CartService cartService;
    private OrderService orderService;
    private PaymentService paymentService;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        passwordEncoder = new BCryptPasswordEncoder();
        userRepo = new InMemoryUserRepo();
        customerRepo = new InMemoryCustomerRepo();
        productRepository = new InMemoryProductRepository();
        orderRepository = new InMemoryOrderRepository();
        paymentRepository = new InMemoryPaymentRepository();
        invoicesRepository = new InMemoryInvoicesRepository();
        packageRepository = new InMemoryPackageRepository();
        subscriptionRepository = new InMemorySubscriptionRepository(packageRepository, customerRepo);
        jdbcTemplate = new StubJdbcTemplate(orderRepository);
        invoiceService = new StubInvoiceService(invoicesRepository, orderRepository);
        subscriptionService = new SubscriptionService();
        ReflectionTestUtils.setField(subscriptionService, "subscriptionRepository", subscriptionRepository);
        ReflectionTestUtils.setField(subscriptionService, "customerRepo", customerRepo);
        ReflectionTestUtils.setField(subscriptionService, "packageRepository", packageRepository);
        ReflectionTestUtils.setField(subscriptionService, "orderRepository", orderRepository);

        User seedUser = new User("US_USER01", "nguyenvana", passwordEncoder.encode("password"),
                "ROLE_USER", "vana@gmail.com", null, LocalDateTime.now(), LocalDateTime.now());
        userRepo.save(seedUser);
        customerRepo.save(new Customer("CUS_001", "US_USER01", "Nguyễn Văn A", null, true, "HCM", "0901234567"));

        User adminUser = new User("US_ADMIN", "admin", passwordEncoder.encode("password"),
                "ROLE_ADMIN", "admin@doan.vn", null, LocalDateTime.now(), LocalDateTime.now());
        userRepo.save(adminUser);
        customerRepo.save(new Customer("CUS_ADMIN", "US_ADMIN", "Quản Trị Viên", null, true, "HCM", "0909999999"));

        packageRepository.save(new Package("PKG_001", "Gói Tập 1 Tháng", "Gói 30 ngày", 30, 450000, true));

        productRepository.save(new Product("PROD_001", "Whey Protein Isolate 5lbs (Vị Chocolate)", 1650000, 3, "Whey", null, true));
        productRepository.save(new Product("PROD_002", "Bình Lắc Tập Gym Shaker 700ml", 120000, 10, "Shaker", null, true));
        productRepository.save(new Product("PROD_003", "Găng Tay Tập Gym Có Đệm Lưng", 180000, 8, "Gloves", null, true));
        productRepository.save(new Product("PROD_004", "Dây Kháng Lực Band Tập Mông Đùi", 150000, 6, "Band", null, true));

        userService = new UserService(userRepo, customerRepo, passwordEncoder);
        productService = new ProductService(productRepository);

        customerService = new CustomerService();
        ReflectionTestUtils.setField(customerService, "cusRepo", customerRepo);
        ReflectionTestUtils.setField(customerService, "userRepo", userRepo);
        ReflectionTestUtils.setField(customerService, "subRepo", subscriptionRepository);
        ReflectionTestUtils.setField(customerService, "orderRepo", orderRepository);
        ReflectionTestUtils.setField(customerService, "subscriptionService", subscriptionService);

        cartRepository = new InMemoryCartRepository(productRepository, packageRepository);
        cartService = new CartService(new MockHttpSession());
        ReflectionTestUtils.setField(cartService, "productService", productService);
        ReflectionTestUtils.setField(cartService, "packageService", new PackageService(packageRepository));
        ReflectionTestUtils.setField(cartService, "cartRepository", cartRepository);
        ReflectionTestUtils.setField(cartService, "customerRepo", customerRepo);

        orderService = new OrderService();
        ReflectionTestUtils.setField(orderService, "cusRepo", customerRepo);
        ReflectionTestUtils.setField(orderService, "orderRepo", orderRepository);
        ReflectionTestUtils.setField(orderService, "subRepo", subscriptionRepository);
        ReflectionTestUtils.setField(orderService, "productService", productService);
        ReflectionTestUtils.setField(orderService, "userRepo", userRepo);
        ReflectionTestUtils.setField(orderService, "subscriptionService", subscriptionService);
        ReflectionTestUtils.setField(orderService, "invoiceService", invoiceService);
        ReflectionTestUtils.setField(orderService, "paymentRepository", paymentRepository);
        ReflectionTestUtils.setField(orderService, "cartRepository", cartRepository);

        paymentService = new PaymentService();
        ReflectionTestUtils.setField(paymentService, "paymentRepository", paymentRepository);
        ReflectionTestUtils.setField(paymentService, "orderRepository", orderRepository);
        ReflectionTestUtils.setField(paymentService, "productService", productService);
        ReflectionTestUtils.setField(paymentService, "invoiceService", invoiceService);
        ReflectionTestUtils.setField(paymentService, "jdbcTemplate", jdbcTemplate);
        ReflectionTestUtils.setField(paymentService, "subscriptionService", subscriptionService);
        paymentService.setRandomSupplier(() -> 0.2);

        AuthController authController = new AuthController();
        ReflectionTestUtils.setField(authController, "userService", userService);

        CustomerController customerController = new CustomerController();
        ReflectionTestUtils.setField(customerController, "customerService", customerService);
        ReflectionTestUtils.setField(customerController, "customerRepo", customerRepo);

        CartController cartController = new CartController();
        ReflectionTestUtils.setField(cartController, "cartService", cartService);

        OrderController orderController = new OrderController();
        ReflectionTestUtils.setField(orderController, "orderService", orderService);
        ReflectionTestUtils.setField(orderController, "paymentRepository", paymentRepository);
        ReflectionTestUtils.setField(orderController, "invoicesRepository", invoicesRepository);
        ReflectionTestUtils.setField(orderController, "paymentService", paymentService);

        PaymentController paymentController = new PaymentController();
        ReflectionTestUtils.setField(paymentController, "paymentService", paymentService);

        InvoiceController invoiceController = new InvoiceController();
        ReflectionTestUtils.setField(invoiceController, "invoiceService", invoiceService);
        ReflectionTestUtils.setField(invoiceController, "invoicesRepository", invoicesRepository);

        ProductController productController = new ProductController(productService);

        SubscriptionController subscriptionController = new SubscriptionController();
        ReflectionTestUtils.setField(subscriptionController, "subscriptionService", subscriptionService);
        ReflectionTestUtils.setField(subscriptionController, "customerRepo", customerRepo);

        mockMvc = MockMvcBuilders.standaloneSetup(
                        authController, customerController, cartController,
                        orderController, paymentController, invoiceController,
                        productController, subscriptionController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void item1_fullNameRejectsDigitsAndAllowsVietnamese() throws Exception {
        UserRegisterRequest badReq = new UserRegisterRequest(
                "user1", "secret123", "Nguyễn Văn 1", "0902223334", "u1@test.vn", true, "HCM", null);
        assertThrows(IllegalArgumentException.class, () -> userService.registerUser(badReq));

        CustomerUpdateProfileRequest badUpdate = new CustomerUpdateProfileRequest("Trần Thị B9", "0901234567", "HN", null, false);
        assertThrows(IllegalArgumentException.class, () -> customerService.updateProfile("US_USER01", badUpdate));

        mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"u99\",\"password\":\"secret123\",\"name\":\"Le Van 2\",\"phone\":\"0902223334\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists());

        UserRegisterRequest goodReq = new UserRegisterRequest(
                "nguyenvanan", "secret123", "Đặng Thị Hồng Nhung", "0902223334", "nhung@test.vn", false, "HCM", null);
        UserResponse res = userService.registerUser(goodReq);
        assertEquals("Đặng Thị Hồng Nhung", res.getName());
    }

    @Test
    void item2_phoneValidationRequiresLeadingZero() throws Exception {
        UserRegisterRequest badPhoneReg = new UserRegisterRequest(
                "user2", "secret123", "Nguyễn Văn B", "901234567", "u2@test.vn", true, "HCM", null);
        assertThrows(IllegalArgumentException.class, () -> userService.registerUser(badPhoneReg));

        assertThrows(IllegalArgumentException.class,
                () -> userService.login(new UserLoginRequest(null, null, "84901234567", "password")));
        assertThrows(IllegalArgumentException.class,
                () -> userService.login(new UserLoginRequest("901234567", "password")));

        CustomerUpdateProfileRequest badProfilePhone = new CustomerUpdateProfileRequest("Nguyễn Văn A", "1234567890", "HCM", null, true);
        assertThrows(IllegalArgumentException.class, () -> customerService.updateProfile("US_USER01", badProfilePhone));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"phone\":\"901234567\",\"password\":\"password\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists());

        UserResponse phoneLoginRes = userService.login(new UserLoginRequest(null, null, "0901234567", "password"));
        assertEquals("US_USER01", phoneLoginRes.getUserId());
    }

    @Test
    void item3_nonExistentEmailCannotLoginOrAutoCreate() throws Exception {
        int initialUsers = userRepo.users.size();
        assertThrows(UnauthorizedException.class,
                () -> userService.login(new UserLoginRequest("missing@gmail.com", "anypass")));
        assertThrows(UnauthorizedException.class,
                () -> userService.login(new UserLoginRequest(null, "missing@gmail.com", null, "anypass")));
        assertEquals(initialUsers, userRepo.users.size());

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"missing@gmail.com\",\"password\":\"anypass\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));

        UserResponse ok = userService.login(new UserLoginRequest("vana@gmail.com", "password"));
        assertEquals("US_USER01", ok.getUserId());
    }

    @Test
    void item4_stockLimitEnforcedWithExactAvailableStock() throws Exception {
        InsufficientStockException cartEx = assertThrows(InsufficientStockException.class,
                () -> cartService.addItem(new CartItemRequest("PROD_001", 4, false)));
        assertEquals(3, cartEx.getAvailableStock());
        assertTrue(cartEx.getMessage().contains("3"));

        cartService.addItem(new CartItemRequest("PROD_001", 2, false));
        InsufficientStockException updateEx = assertThrows(InsufficientStockException.class,
                () -> cartService.updateQuantity("PROD_001", 5));
        assertEquals(3, updateEx.getAvailableStock());

        mockMvc.perform(post("/api/cart/add-item")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":\"PROD_001\",\"quantity\":5,\"isPackage\":false}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("INSUFFICIENT_STOCK"))
                .andExpect(jsonPath("$.availableStock").value(3));

        mockMvc.perform(post("/api/orders/checkout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerId\":\"CUS_001\",\"items\":[{\"productId\":\"PROD_001\",\"quantity\":5,\"price\":1650000}]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("INSUFFICIENT_STOCK"))
                .andExpect(jsonPath("$.availableStock").value(3));
    }

    @Test
    void item5_paymentSuccessDeductsStockOnceWithoutDoubleDeduction() throws Exception {
        OrderItem item = new OrderItem("ITEM_1", "ORD_100", null, "PROD_001", 2, 1650000);
        Order order = orderService.createOrder("CUS_001", List.of(item));
        assertEquals(OrderStatus.PENDING, order.getStatus());
        assertEquals(3L, productRepository.findActiveByID("PROD_001").orElseThrow().getStockQuantity());

        paymentService.retryPayment(order.getId(), "BANK_TRANSFER");
        assertTrue(paymentService.confirmMockSuccess(order.getId()));
        assertEquals(1L, productRepository.findActiveByID("PROD_001").orElseThrow().getStockQuantity());
        assertEquals(OrderStatus.COMPLETED, orderRepository.findById(order.getId()).getStatus());
        assertTrue(invoicesRepository.findByOrderId(order.getId()).isPresent());

        assertFalse(paymentService.confirmMockSuccess(order.getId()));
        assertEquals(1L, productRepository.findActiveByID("PROD_001").orElseThrow().getStockQuantity());

        mockMvc.perform(get("/api/product/PROD_001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stockQuantity").value(1));
    }

    @Test
    void item6_pendingOrderNotMarkedPaidAndSupportsRetry() throws Exception {
        OrderItem item = new OrderItem("ITEM_2", "ORD_200", null, "PROD_002", 2, 120000);
        Order pendingOrder = orderService.createOrder("CUS_001", List.of(item));

        mockMvc.perform(get("/api/orders/" + pendingOrder.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.paid").value(false))
                .andExpect(jsonPath("$.totalPaid").value(0))
                .andExpect(jsonPath("$.paymentStatus").value("PENDING"))
                .andExpect(jsonPath("$.invoiceNumber").doesNotExist());

        mockMvc.perform(get("/api/invoices/order/" + pendingOrder.getId()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));

        PaymentUrlResponse retryRes = paymentService.retryPayment(pendingOrder.getId(), "MOMO");
        assertEquals(pendingOrder.getId(), retryRes.getOrderId());
        assertEquals("MOMO", retryRes.getPaymentMethod());
        assertEquals(240000L, retryRes.getTotalAmount());

        mockMvc.perform(post("/api/payment/retry/" + pendingOrder.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"paymentMethod\":\"BANK_TRANSFER\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderId").value(pendingOrder.getId()))
                .andExpect(jsonPath("$.paymentMethod").value("BANK_TRANSFER"))
                .andExpect(jsonPath("$.totalAmount").value(240000));

        mockMvc.perform(post("/api/payment/mock-success")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"orderId\":\"" + pendingOrder.getId() + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUCCESS"));

        mockMvc.perform(get("/api/orders/" + pendingOrder.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"))
                .andExpect(jsonPath("$.paid").value(true))
                .andExpect(jsonPath("$.totalPaid").value(240000));
    }

    @Test
    void item7_vietnameseAccentInsensitiveProductSearch() throws Exception {
        List<ProductResponse> r1 = productService.searchProductsByName("binh lac");
        assertEquals(1, r1.size());
        assertEquals("PROD_002", r1.get(0).getId());

        List<ProductResponse> r2 = productService.searchProductsByName("DEM LUNG");
        assertEquals(1, r2.size());
        assertEquals("PROD_003", r2.get(0).getId());

        List<ProductResponse> r3 = productService.searchProductsByName("day khang luc");
        assertEquals(1, r3.size());
        assertEquals("PROD_004", r3.get(0).getId());

        mockMvc.perform(get("/api/product/search/day khang luc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value("PROD_004"));
    }

    @Test
    void registrationCheckAvailabilityReturnsFieldConflictsAndOk() throws Exception {
        mockMvc.perform(get("/api/auth/check-availability")
                        .param("username", "nguyenvana"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.available").value(false))
                .andExpect(jsonPath("$.field").value("username"))
                .andExpect(jsonPath("$.message").value("Tên đăng nhập đã tồn tại."));

        mockMvc.perform(get("/api/auth/check-availability")
                        .param("email", "vana@gmail.com")
                        .param("phone", "0909998887"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.available").value(false))
                .andExpect(jsonPath("$.field").value("email"))
                .andExpect(jsonPath("$.message").value("Email đã được sử dụng."));

        mockMvc.perform(get("/api/auth/check-availability")
                        .param("email", "newuser@gmail.com")
                        .param("phone", "0901234567"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.available").value(false))
                .andExpect(jsonPath("$.field").value("phone"))
                .andExpect(jsonPath("$.message").value("Số điện thoại đã được sử dụng."));

        mockMvc.perform(get("/api/auth/check-availability")
                        .param("username", "brandnewuser")
                        .param("email", "brandnew@gmail.com")
                        .param("phone", "0911222333"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.available").value(true));
    }

    @Test
    void singlePaymentConfirmSupports60PercentSuccessAnd40PercentFailKeepingPending() throws Exception {
        OrderItem item = new OrderItem("ITEM_PAY", "ORD_TMP", null, "PROD_002", 1, 120000);
        Order order = orderService.createOrder("CUS_001", List.of(item));

        paymentService.setRandomSupplier(() -> 0.75);
        mockMvc.perform(post("/api/payment/confirm/" + order.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("PAYMENT_FAILED"));

        assertEquals(OrderStatus.PENDING, orderRepository.findById(order.getId()).getStatus());
        assertEquals(10L, productRepository.findActiveByID("PROD_002").orElseThrow().getStockQuantity());

        paymentService.setRandomSupplier(() -> 0.25);
        mockMvc.perform(post("/api/payment/confirm/" + order.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUCCESS"));

        assertEquals(OrderStatus.COMPLETED, orderRepository.findById(order.getId()).getStatus());
        assertEquals(9L, productRepository.findActiveByID("PROD_002").orElseThrow().getStockQuantity());
    }

    @Test
    void purchasedPackageCreatesActiveSubscriptionVisibleInProfileAndSubscriptions() throws Exception {
        OrderItem pkgItem = new OrderItem("ITEM_PKG", "ORD_PKG", "PKG_001", null, 1, 450000);
        Order order = orderService.createOrder("US_USER01", List.of(pkgItem));

        paymentService.setRandomSupplier(() -> 0.1);
        mockMvc.perform(post("/api/payment/confirm/" + order.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUCCESS"));

        mockMvc.perform(get("/api/customer/profile/US_USER01"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.subscriptionList[0].packageName").value("Gói Tập 1 Tháng"))
                .andExpect(jsonPath("$.subscriptionList[0].status").value("ACTIVE"))
                .andExpect(jsonPath("$.subscriptions[0].packageName").value("Gói Tập 1 Tháng"));

        mockMvc.perform(get("/api/subscriptions/customer/CUS_001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].packageName").value("Gói Tập 1 Tháng"))
                .andExpect(jsonPath("$[0].status").value("ACTIVE"));
    }

    @Test
    void pendingOrderHasFiveMinuteExpiryAndAutoCancelsWhenExpired() throws Exception {
        OrderItem item = new OrderItem("ITEM_EXP", "ORD_EXP", null, "PROD_002", 1, 120000);
        Order freshOrder = orderService.createOrder("CUS_001", List.of(item));

        mockMvc.perform(get("/api/orders/" + freshOrder.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.expiredAt").exists())
                .andExpect(jsonPath("$.expiredAtMs").isNumber())
                .andExpect(jsonPath("$.remainingSeconds").isNumber());

        freshOrder.setCreatedAt(LocalDateTime.now().minusMinutes(6));
        orderService.expireStalePendingOrders();
        assertEquals(OrderStatus.CANCELLED, orderRepository.findById(freshOrder.getId()).getStatus());

        mockMvc.perform(post("/api/payment/confirm/" + freshOrder.getId()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void changePasswordWorksForCustomerAndAdmin() throws Exception {
        mockMvc.perform(post("/api/auth/change-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userId\":\"US_USER01\",\"currentPassword\":\"wrongpass\",\"newPassword\":\"newpass123\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Mật khẩu hiện tại không chính xác!"));

        mockMvc.perform(post("/api/auth/change-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userId\":\"US_USER01\",\"currentPassword\":\"password\",\"newPassword\":\"123\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Mật khẩu mới phải có ít nhất 6 ký tự!"));

        mockMvc.perform(post("/api/auth/change-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userId\":\"US_USER01\",\"currentPassword\":\"password\",\"newPassword\":\"newpass123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Đổi mật khẩu thành công!"));

        mockMvc.perform(post("/api/auth/change-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userId\":\"US_ADMIN\",\"currentPassword\":\"password\",\"newPassword\":\"adminpass123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Đổi mật khẩu thành công!"));

        assertEquals("US_USER01", userService.login(new UserLoginRequest("nguyenvana", "newpass123")).getUserId());
        assertEquals("US_ADMIN", userService.login(new UserLoginRequest("admin", "adminpass123")).getUserId());
        assertThrows(UnauthorizedException.class, () -> userService.login(new UserLoginRequest("nguyenvana", "password")));
    }

    @Test
    void updateProductTogglesStatusFromFalseBackToTrue() throws Exception {
        Product p = productRepository.findByID("PROD_002").orElseThrow();
        p.deactivate();
        assertFalse(productRepository.findByID("PROD_002").orElseThrow().isStatus());

        ProductRequest req = new ProductRequest(
                p.getName(), p.getPrice(), p.getStockQuantity(), p.getDescription(), p.getImageUrl(), true);
        ProductResponse updated = productService.updateProduct("PROD_002", req);
        assertTrue(updated.isStatus());
        assertTrue(productRepository.findByID("PROD_002").orElseThrow().isStatus());

        mockMvc.perform(put("/api/product/admin/update/PROD_002")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Bình Lắc Tập Gym Shaker 700ml\",\"price\":120000,\"stockQuantity\":10,\"description\":\"Shaker\",\"imageUrl\":\"\",\"status\":false}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(false));

        mockMvc.perform(put("/api/product/admin/update/PROD_002")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Bình Lắc Tập Gym Shaker 700ml\",\"price\":120000,\"stockQuantity\":10,\"description\":\"Shaker\",\"imageUrl\":\"\",\"status\":true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(true));
    }

    @Test
    void persistentCartSurvivesAcrossSessionsAndClearsOnCheckout() throws Exception {
        mockMvc.perform(post("/api/cart/add-item")
                        .header("Authorization", "Bearer SESSION_US_USER01")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":\"PROD_002\",\"quantity\":2,\"isPackage\":false}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].id").value("PROD_002"))
                .andExpect(jsonPath("$.items[0].quantity").value(2))
                .andExpect(jsonPath("$.items[0].isPackage").value(false));

        mockMvc.perform(post("/api/cart/add-item")
                        .header("Authorization", "Bearer SESSION_US_USER01")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":\"PKG_001\",\"quantity\":1,\"isPackage\":true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(2));

        mockMvc.perform(get("/api/cart")
                        .param("customerId", "US_USER01"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(2));

        mockMvc.perform(put("/api/cart/update-quantity")
                        .param("customerId", "US_USER01")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":\"PROD_002\",\"quantity\":3,\"isPackage\":false}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].quantity").value(3));

        mockMvc.perform(post("/api/orders/checkout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerId\":\"US_USER01\",\"items\":[{\"productId\":\"PROD_002\",\"quantity\":3,\"price\":120000}]}"))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/cart")
                        .param("customerId", "US_USER01"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(0));
    }

    static class InMemoryUserRepo extends UserRepo {
        final Map<String, User> users = new LinkedHashMap<>();

        @Override public void save(User user) { users.put(user.getId(), user); }
        @Override public Optional<User> findById(String id) { return Optional.ofNullable(users.get(id)); }
        @Override public Optional<User> findByUsername(String username) {
            return users.values().stream().filter(u -> username.equals(u.getUsername())).findFirst();
        }
        @Override public Optional<User> findByEmail(String email) {
            return users.values().stream().filter(u -> email.equalsIgnoreCase(u.getEmail())).findFirst();
        }
        @Override public boolean existsByUsername(String username) { return findByUsername(username).isPresent(); }
        @Override public boolean existsByEmail(String email) { return findByEmail(email).isPresent(); }
        @Override public void updatePassword(String userId, String encodedPassword) {
            User u = users.get(userId);
            if (u != null) u.setHashPassword(encodedPassword);
        }
    }

    static class InMemoryCustomerRepo extends CustomerRepo {
        final Map<String, Customer> customers = new LinkedHashMap<>();

        @Override public void save(Customer customer) { customers.put(customer.getId(), customer); }
        @Override public void update(Customer customer) { customers.put(customer.getId(), customer); }
        @Override public Optional<Customer> findById(String id) { return Optional.ofNullable(customers.get(id)); }
        @Override public Optional<Customer> findByUserId(String userId) {
            return customers.values().stream().filter(c -> userId.equals(c.getUserId())).findFirst();
        }
        @Override public Optional<Customer> findByPhone(String phone) {
            return customers.values().stream().filter(c -> phone.equals(c.getPhone())).findFirst();
        }
        @Override public boolean existsByPhone(String phone) { return findByPhone(phone).isPresent(); }
    }

    static class InMemoryProductRepository extends ProductRepository {
        final Map<String, Product> products = new LinkedHashMap<>();

        @Override public int save(Product p) { products.put(p.getId(), p); return 1; }
        @Override public int update(Product p) { products.put(p.getId(), p); return 1; }
        @Override public Optional<Product> findByID(String id) { return Optional.ofNullable(products.get(id)); }
        @Override public Optional<Product> findActiveByID(String id) {
            return Optional.ofNullable(products.get(id)).filter(Product::isStatus);
        }
        @Override public List<Product> findAll() { return new ArrayList<>(products.values()); }
        @Override public List<Product> findAllActive() {
            return products.values().stream().filter(Product::isStatus).toList();
        }
        @Override public int decreaseStockIfAvailable(String id, long quantity) {
            Product p = products.get(id);
            if (p == null || !p.isStatus() || p.getStockQuantity() < quantity) return 0;
            p.setStockQuantity(p.getStockQuantity() - quantity);
            return 1;
        }
        @Override public int increaseStock(String id, long quantity) {
            Product p = products.get(id);
            if (p == null) return 0;
            p.setStockQuantity(p.getStockQuantity() + quantity);
            return 1;
        }
    }

    static class InMemoryOrderRepository extends OrderRepository {
        final Map<String, Order> orders = new LinkedHashMap<>();

        @Override public int save(Order order) { orders.put(order.getId(), order); return 1; }
        @Override public Order findById(String id) { return orders.get(id); }
        @Override public List<Order> findByCustomerId(String customerId) {
            return orders.values().stream().filter(o -> customerId.equals(o.getCustomerId())).toList();
        }
        @Override public List<Order> findByStatus(String status) {
            return orders.values().stream().filter(o -> status.equals(o.getStatus().name())).toList();
        }
        @Override public List<Order> findAll() { return new ArrayList<>(orders.values()); }
        @Override public void updateOrderStatus(String orderId, OrderStatus status) {
            Order o = orders.get(orderId);
            if (o != null) o.setStatus(status);
        }
    }

    static class InMemoryPaymentRepository extends PaymentRepository {
        final List<Payment> payments = new ArrayList<>();

        @Override public int save(Payment payment) { payments.add(payment); return 1; }
        @Override public List<Payment> findByOrderId(String orderId) {
            return payments.stream().filter(p -> orderId.equals(p.getOrderId())).toList();
        }
        @Override public int updatePendingStatus(String orderId, PaymentStatus status) {
            int count = 0;
            for (Payment p : payments) {
                if (orderId.equals(p.getOrderId()) && p.getPaymentStatus() == PaymentStatus.PENDING) {
                    p.setPaymentStatus(status);
                    count++;
                }
            }
            return count;
        }
        @Override public int updateStatusById(String paymentId, PaymentStatus status, LocalDateTime paymentDate) {
            for (Payment p : payments) {
                if (paymentId.equals(p.getId()) && p.getPaymentStatus() == PaymentStatus.PENDING) {
                    p.setPaymentStatus(status);
                    p.setPaymentDate(paymentDate);
                    return 1;
                }
            }
            return 0;
        }
    }

    static class InMemoryInvoicesRepository extends InvoicesRepository {
        final Map<String, Invoices> invoices = new LinkedHashMap<>();

        @Override public int save(Invoices inv) { invoices.put(inv.getOrderId(), inv); return 1; }
        @Override public Optional<Invoices> findByOrderId(String orderId) {
            return Optional.ofNullable(invoices.get(orderId));
        }
    }

    static class StubJdbcTemplate extends JdbcTemplate {
        private final InMemoryOrderRepository orderRepo;

        StubJdbcTemplate(InMemoryOrderRepository orderRepo) {
            super(new DriverManagerDataSource("jdbc:test-only"));
            this.orderRepo = orderRepo;
        }

        @Override
        public int update(String sql, Object... args) {
            if (sql.contains("UPDATE [orders] SET status = ? WHERE id = ?")) {
                OrderStatus newStatus = OrderStatus.valueOf(args[0].toString());
                String orderId = args[1].toString();
                Order o = orderRepo.findById(orderId);
                if (o != null && (o.getStatus() == OrderStatus.PENDING || o.getStatus() == OrderStatus.CONFIRMED)) {
                    o.setStatus(newStatus);
                    return 1;
                }
                return 0;
            }
            return 0;
        }
    }

    static class StubInvoiceService extends InvoiceService {
        private final InMemoryInvoicesRepository repo;
        private final InMemoryOrderRepository orderRepo;

        StubInvoiceService(InMemoryInvoicesRepository repo, InMemoryOrderRepository orderRepo) {
            this.repo = repo;
            this.orderRepo = orderRepo;
        }

        @Override
        public void createInvoice(String orderId) {
            if (repo.findByOrderId(orderId).isPresent()) return;
            Order o = orderRepo.findById(orderId);
            long total = o != null ? o.getTotalAmount() : 0L;
            repo.save(new Invoices(UUID.randomUUID().toString(), "INV-" + System.currentTimeMillis(), orderId, total, LocalDateTime.now()));
        }
    }

    static class InMemoryPackageRepository extends PackageRepository {
        final Map<String, Package> packages = new LinkedHashMap<>();

        @Override public int save(Package p) { packages.put(p.getId(), p); return 1; }
        @Override public Optional<Package> findById(String id) { return Optional.ofNullable(packages.get(id)); }
        @Override public int getDurationInDaysFromPackage(String packageId) {
            Package p = packages.get(packageId);
            return p != null ? (int) p.getDurationInDays() : 30;
        }
    }

    static class InMemorySubscriptionRepository extends SubscriptionRepository {
        final List<Subscription> subscriptions = new ArrayList<>();
        private final InMemoryPackageRepository packageRepository;
        private final InMemoryCustomerRepo customerRepo;

        InMemorySubscriptionRepository(InMemoryPackageRepository packageRepository, InMemoryCustomerRepo customerRepo) {
            this.packageRepository = packageRepository;
            this.customerRepo = customerRepo;
        }

        @Override public void save(Subscription s) { subscriptions.add(s); }

        @Override public void saveSubscriptionForPackage(String customerId, String packageId) {
            int days = packageRepository.getDurationInDaysFromPackage(packageId);
            LocalDateTime start = LocalDateTime.now();
            Subscription sub = new Subscription();
            sub.setId(UUID.randomUUID().toString());
            sub.setCustomerId(customerId);
            sub.setPackageId(packageId);
            sub.setStartDate(start);
            sub.setEndDate(start.plusDays(days));
            sub.setStatus(SubscriptionStatus.ACTIVE);
            save(sub);
        }

        @Override public List<Subscription> findByUserId(String userId) {
            Optional<Customer> cus = customerRepo.findByUserId(userId);
            if (cus.isEmpty()) return List.of();
            String cusId = cus.get().getId();
            return subscriptions.stream().filter(s -> cusId.equals(s.getCustomerId())).toList();
        }
    }

    static class InMemoryCartRepository extends CartRepository {
        private final InMemoryProductRepository productRepository;
        private final InMemoryPackageRepository packageRepository;
        private final Map<String, String> customerCarts = new LinkedHashMap<>();
        private final Map<String, List<StoredCartItem>> cartItems = new LinkedHashMap<>();

        static class StoredCartItem {
            String packageId;
            String productId;
            int quantity;

            StoredCartItem(String packageId, String productId, int quantity) {
                this.packageId = packageId;
                this.productId = productId;
                this.quantity = quantity;
            }
        }

        InMemoryCartRepository(InMemoryProductRepository productRepository, InMemoryPackageRepository packageRepository) {
            this.productRepository = productRepository;
            this.packageRepository = packageRepository;
        }

        @Override
        public Optional<String> findCartIdByCustomerId(String customerId) {
            return Optional.ofNullable(customerCarts.get(customerId));
        }

        @Override
        public String getOrCreateCartId(String customerId) {
            return customerCarts.computeIfAbsent(customerId, k -> {
                String id = "CART_" + UUID.randomUUID().toString().substring(0, 8);
                cartItems.put(id, new ArrayList<>());
                return id;
            });
        }

        @Override
        public List<CartItem> findItemsByCustomerId(String customerId) {
            String cartId = customerCarts.get(customerId);
            if (cartId == null) return List.of();
            List<StoredCartItem> stored = cartItems.getOrDefault(cartId, List.of());
            List<CartItem> result = new ArrayList<>();
            for (StoredCartItem s : stored) {
                if (s.packageId != null) {
                    packageRepository.findById(s.packageId).ifPresent(pkg -> result.add(new CartItem(pkg)));
                } else if (s.productId != null) {
                    productRepository.findByID(s.productId).ifPresent(prod -> result.add(new CartItem(prod, s.quantity)));
                }
            }
            return result;
        }

        @Override
        public Optional<Integer> findProductQuantity(String cartId, String productId) {
            return cartItems.getOrDefault(cartId, List.of()).stream()
                    .filter(i -> productId.equals(i.productId))
                    .map(i -> i.quantity)
                    .findFirst();
        }

        @Override
        public boolean existsPackageInCart(String cartId, String packageId) {
            return cartItems.getOrDefault(cartId, List.of()).stream()
                    .anyMatch(i -> packageId.equals(i.packageId));
        }

        @Override
        public void addPackageItem(String cartId, String packageId) {
            cartItems.computeIfAbsent(cartId, k -> new ArrayList<>())
                    .add(new StoredCartItem(packageId, null, 1));
        }

        @Override
        public void addOrUpdateProductItem(String cartId, String productId, int quantity) {
            List<StoredCartItem> list = cartItems.computeIfAbsent(cartId, k -> new ArrayList<>());
            for (StoredCartItem i : list) {
                if (productId.equals(i.productId)) {
                    i.quantity = quantity;
                    return;
                }
            }
            list.add(new StoredCartItem(null, productId, quantity));
        }

        @Override
        public int updateProductQuantity(String cartId, String productId, int quantity) {
            List<StoredCartItem> list = cartItems.getOrDefault(cartId, List.of());
            for (StoredCartItem i : list) {
                if (productId.equals(i.productId)) {
                    i.quantity = quantity;
                    return 1;
                }
            }
            return 0;
        }

        @Override
        public void removeItem(String cartId, String itemId, boolean isPackage) {
            List<StoredCartItem> list = cartItems.get(cartId);
            if (list == null) return;
            list.removeIf(i -> isPackage ? itemId.equals(i.packageId) : itemId.equals(i.productId));
        }

        @Override
        public void clearCart(String customerId) {
            String cartId = customerCarts.get(customerId);
            if (cartId != null) {
                cartItems.getOrDefault(cartId, new ArrayList<>()).clear();
            }
        }
    }
}
