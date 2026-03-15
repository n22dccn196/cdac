package vn.ptithcm.e22.myauction.dto;

import vn.ptithcm.e22.myauction.entity.Product;
import vn.ptithcm.e22.myauction.entity.WinnerTransfer;

import java.time.LocalDateTime;

public class ExpiredAssetDTO {
    private Product product;
    private Double originalPrice;
    private String transferReason;
    private LocalDateTime transferTime;
    private String newWinnerName;
    private Double newPrice;

    public ExpiredAssetDTO() {
    }

    public ExpiredAssetDTO(WinnerTransfer winnerTransfer) {
        this.product = winnerTransfer.getProduct();
        this.originalPrice = winnerTransfer.getOriginalPrice();
        this.transferReason = winnerTransfer.getTransferReason();
        this.transferTime = winnerTransfer.getTransferTime();
        this.newWinnerName = winnerTransfer.getNewWinner().getName();
        this.newPrice = winnerTransfer.getNewPrice();
    }

    // Getters and setters
    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public Double getOriginalPrice() {
        return originalPrice;
    }

    public void setOriginalPrice(Double originalPrice) {
        this.originalPrice = originalPrice;
    }

    public String getTransferReason() {
        return transferReason;
    }

    public void setTransferReason(String transferReason) {
        this.transferReason = transferReason;
    }

    public LocalDateTime getTransferTime() {
        return transferTime;
    }

    public void setTransferTime(LocalDateTime transferTime) {
        this.transferTime = transferTime;
    }

    public String getNewWinnerName() {
        return newWinnerName;
    }

    public void setNewWinnerName(String newWinnerName) {
        this.newWinnerName = newWinnerName;
    }

    public Double getNewPrice() {
        return newPrice;
    }

    public void setNewPrice(Double newPrice) {
        this.newPrice = newPrice;
    }
}
