package vn.doan.config;

public class InsufficientStockException extends RuntimeException {
    private final String productId;
    private final String productName;
    private final long requestedQuantity;
    private final long availableStock;

    public InsufficientStockException(String productId, String productName, long requestedQuantity, long availableStock) {
        super(buildMessage(productName, productId, availableStock));
        this.productId = productId;
        this.productName = productName;
        this.requestedQuantity = requestedQuantity;
        this.availableStock = availableStock;
    }

    private static String buildMessage(String productName, String productId, long availableStock) {
        String displayName = (productName != null && !productName.isBlank()) ? productName : productId;
        if (availableStock <= 0) {
            return "Sản phẩm \"" + displayName + "\" đã hết hàng (còn 0 sản phẩm).";
        }
        return "Sản phẩm \"" + displayName + "\" chỉ còn tối đa " + availableStock + " sản phẩm trong kho.";
    }

    public String getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public long getRequestedQuantity() {
        return requestedQuantity;
    }

    public long getAvailableStock() {
        return availableStock;
    }
}
