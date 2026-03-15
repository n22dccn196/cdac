package vn.ptithcm.e22.myauction.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class MomoCreatePaymentResponseModel {
    @JsonProperty("requestId")
    private String requestId;

    @JsonProperty("errorCode")
    private int errorCode;

    @JsonProperty("orderId")
    private String orderId;

    @JsonProperty("message")
    private String message;

    @JsonProperty("localMessage")
    private String localMessage;

    @JsonProperty("requestType")
    private String requestType;

    @JsonProperty("payUrl")
    private String payUrl;

    @JsonProperty("signature")
    private String signature;

    @JsonProperty("qrCodeUrl")
    private String qrCodeUrl;

    @JsonProperty("deeplink")
    private String deeplink;

    @JsonProperty("deeplinkWebInApp")
    private String deeplinkWebInApp;

    // Constructors
    public MomoCreatePaymentResponseModel() {
    }

    // Getters and Setters
    public String getRequestId() {
        return requestId;
    }

    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }

    public int getErrorCode() {
        return errorCode;
    }

    public void setErrorCode(int errorCode) {
        this.errorCode = errorCode;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getLocalMessage() {
        return localMessage;
    }

    public void setLocalMessage(String localMessage) {
        this.localMessage = localMessage;
    }

    public String getRequestType() {
        return requestType;
    }

    public void setRequestType(String requestType) {
        this.requestType = requestType;
    }

    public String getPayUrl() {
        return payUrl;
    }

    public void setPayUrl(String payUrl) {
        this.payUrl = payUrl;
    }

    public String getSignature() {
        return signature;
    }

    public void setSignature(String signature) {
        this.signature = signature;
    }

    public String getQrCodeUrl() {
        return qrCodeUrl;
    }

    public void setQrCodeUrl(String qrCodeUrl) {
        this.qrCodeUrl = qrCodeUrl;
    }

    public String getDeeplink() {
        return deeplink;
    }

    public void setDeeplink(String deeplink) {
        this.deeplink = deeplink;
    }

    public String getDeeplinkWebInApp() {
        return deeplinkWebInApp;
    }

    public void setDeeplinkWebInApp(String deeplinkWebInApp) {
        this.deeplinkWebInApp = deeplinkWebInApp;
    }
}
