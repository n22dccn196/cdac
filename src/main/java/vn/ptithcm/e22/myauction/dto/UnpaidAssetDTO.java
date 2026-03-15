package vn.ptithcm.e22.myauction.dto;

import vn.ptithcm.e22.myauction.entity.Product;
import vn.ptithcm.e22.myauction.entity.Auction_Detail;
import vn.ptithcm.e22.myauction.entity.PaymentRequest;
import vn.ptithcm.e22.myauction.entity.WinnerTransfer;

import java.time.LocalDateTime;
import java.util.List;

public class UnpaidAssetDTO {
    private Product product;
    private Auction_Detail currentWinner; // Winner hiện tại (có thể đã được transfer)
    private List<Auction_Detail> allBidders; // Tất cả người đấu giá theo thứ tự giá cao xuống thấp
    private PaymentRequest paymentRequest; // Yêu cầu thanh toán hiện tại (nếu có)
    private List<WinnerTransfer> transferHistory; // Lịch sử chuyển đổi
    private Integer transferCount; // Số lần đã chuyển
    private Long daysSinceAuctionEnd; // Số ngày kể từ khi kết thúc đấu giá
    private boolean hasPaymentRequest; // Có yêu cầu thanh toán không
    private String paymentStatus; // Trạng thái thanh toán

    public UnpaidAssetDTO() {
    }

    public UnpaidAssetDTO(Product product, Auction_Detail currentWinner, List<Auction_Detail> allBidders) {
        this.product = product;
        this.currentWinner = currentWinner;
        this.allBidders = allBidders;
        this.transferCount = 0;
        this.hasPaymentRequest = false;
        this.paymentStatus = "NONE";

        // Calculate days since auction end (using product approval time as proxy for
        // auction end)
        if (product.getApprovedAt() != null) {
            this.daysSinceAuctionEnd = java.time.Duration.between(
                    product.getApprovedAt(), LocalDateTime.now()).toDays();
        } else {
            this.daysSinceAuctionEnd = 0L;
        }
    }

    // Getters and setters
    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public Auction_Detail getCurrentWinner() {
        return currentWinner;
    }

    public void setCurrentWinner(Auction_Detail currentWinner) {
        this.currentWinner = currentWinner;
    }

    public List<Auction_Detail> getAllBidders() {
        return allBidders;
    }

    public void setAllBidders(List<Auction_Detail> allBidders) {
        this.allBidders = allBidders;
    }

    public PaymentRequest getPaymentRequest() {
        return paymentRequest;
    }

    public void setPaymentRequest(PaymentRequest paymentRequest) {
        this.paymentRequest = paymentRequest;
        if (paymentRequest != null) {
            this.hasPaymentRequest = true;
            this.paymentStatus = paymentRequest.getPaymentStatus().name();
        }
    }

    public List<WinnerTransfer> getTransferHistory() {
        return transferHistory;
    }

    public void setTransferHistory(List<WinnerTransfer> transferHistory) {
        this.transferHistory = transferHistory;
        this.transferCount = transferHistory != null ? transferHistory.size() : 0;
    }

    public Integer getTransferCount() {
        return transferCount;
    }

    public void setTransferCount(Integer transferCount) {
        this.transferCount = transferCount;
    }

    public Long getDaysSinceAuctionEnd() {
        return daysSinceAuctionEnd;
    }

    public void setDaysSinceAuctionEnd(Long daysSinceAuctionEnd) {
        this.daysSinceAuctionEnd = daysSinceAuctionEnd;
    }

    public boolean isHasPaymentRequest() {
        return hasPaymentRequest;
    }

    public void setHasPaymentRequest(boolean hasPaymentRequest) {
        this.hasPaymentRequest = hasPaymentRequest;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    // Helper methods
    public Auction_Detail getNextBidder() {
        if (allBidders != null && allBidders.size() > transferCount + 1) {
            return allBidders.get(transferCount + 1);
        }
        return null;
    }

    public boolean hasNextBidder() {
        return getNextBidder() != null;
    }

    public boolean isOverdue() {
        return daysSinceAuctionEnd > 3; // Quá hạn nếu đã 3 ngày không thanh toán
    }

    public boolean isUrgent() {
        return daysSinceAuctionEnd > 7; // Khẩn cấp nếu đã 7 ngày
    }
}
