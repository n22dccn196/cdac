package vn.ptithcm.e22.myauction.dto;

public class OrderInfoModel {
    private String orderId;
    private String fullName;
    private String orderInfo;
    private Long amount;
    private String productId;

    // Constructors
    public OrderInfoModel() {
    }

    public OrderInfoModel(String fullName, String orderInfo, Long amount, String productId) {
        this.fullName = fullName;
        this.orderInfo = orderInfo;
        this.amount = amount;
        this.productId = productId;
    }

    // Getters and Setters
    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getOrderInfo() {
        return orderInfo;
    }

    public void setOrderInfo(String orderInfo) {
        this.orderInfo = orderInfo;
    }

    public Long getAmount() {
        return amount;
    }

    public void setAmount(Long amount) {
        this.amount = amount;
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }
}
