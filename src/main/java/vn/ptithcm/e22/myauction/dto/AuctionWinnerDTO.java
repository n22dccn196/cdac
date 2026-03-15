package vn.ptithcm.e22.myauction.dto;

public class AuctionWinnerDTO {
    private String userName;
    private Double price;

    public AuctionWinnerDTO() {}

    public AuctionWinnerDTO(String userName, Double price) {
        this.userName = userName;
        this.price = price;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }
}


