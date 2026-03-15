package vn.ptithcm.e22.myauction.dto;

import vn.ptithcm.e22.myauction.entity.PaymentRequest;
import vn.ptithcm.e22.myauction.entity.Product;

public class PurchasedAssetDTO {
    private Product product;
    private Double winningPrice;
    private String auctionTime;
    private PaymentRequest paymentRequest;
    private String paymentStatus;

    public PurchasedAssetDTO() {
    }

    public PurchasedAssetDTO(Product product, Double winningPrice, String auctionTime, PaymentRequest paymentRequest) {
        this.product = product;
        this.winningPrice = winningPrice;
        this.auctionTime = auctionTime;
        this.paymentRequest = paymentRequest;

        if (paymentRequest == null) {
            this.paymentStatus = "UNPAID"; // Chưa thanh toán
        } else {
            switch (paymentRequest.getPaymentStatus()) {
                case PENDING:
                    this.paymentStatus = "PENDING"; // Đợi xác nhận
                    break;
                case CONFIRMED:
                    this.paymentStatus = "PAID"; // Đã thanh toán
                    break;
                case REJECTED:
                    this.paymentStatus = "UNPAID"; // Chưa thanh toán (bị từ chối)
                    break;
                default:
                    this.paymentStatus = "UNPAID";
            }
        }
    }

    // Getters and setters
    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public Double getWinningPrice() {
        return winningPrice;
    }

    public void setWinningPrice(Double winningPrice) {
        this.winningPrice = winningPrice;
    }

    public String getAuctionTime() {
        return auctionTime;
    }

    public void setAuctionTime(String auctionTime) {
        this.auctionTime = auctionTime;
    }

    public PaymentRequest getPaymentRequest() {
        return paymentRequest;
    }

    public void setPaymentRequest(PaymentRequest paymentRequest) {
        this.paymentRequest = paymentRequest;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    // Helper methods
    public boolean isPaid() {
        return "PAID".equals(this.paymentStatus);
    }

    public boolean isUnpaid() {
        return "UNPAID".equals(this.paymentStatus);
    }

    public boolean isPending() {
        return "PENDING".equals(this.paymentStatus);
    }
}
