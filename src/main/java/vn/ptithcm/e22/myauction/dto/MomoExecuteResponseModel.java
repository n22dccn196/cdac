package vn.ptithcm.e22.myauction.dto;

public class MomoExecuteResponseModel {
    private String orderId;
    private String amount;
    private String fullName;
    private String orderInfo;

    // Constructors
    public MomoExecuteResponseModel() {
    }

    public MomoExecuteResponseModel(String orderId, String amount, String fullName, String orderInfo) {
        this.orderId = orderId;
        this.amount = amount;
        this.fullName = fullName;
        this.orderInfo = orderInfo;
    }

    // Getters and Setters
    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getAmount() {
        return amount;
    }

    public void setAmount(String amount) {
        this.amount = amount;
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
}
